package com.residuos.lixoeletronico.service;

import com.residuos.lixoeletronico.dto.balanco.BalancoMassaResponse;
import com.residuos.lixoeletronico.dto.balanco.ItemInventarioCategoriaDTO;
import com.residuos.lixoeletronico.model.Empresa;
import com.residuos.lixoeletronico.model.LoteResiduo;
import com.residuos.lixoeletronico.model.enums.CategoriaMaterial;
import com.residuos.lixoeletronico.model.enums.StatusLote;
import com.residuos.lixoeletronico.repository.EmpresaRepository;
import com.residuos.lixoeletronico.repository.LoteResiduoRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
public class BalancoMassaService {

    private final LoteResiduoRepository loteResiduoRepository;
    private final EmpresaRepository empresaRepository;

    public BalancoMassaService(
        LoteResiduoRepository loteResiduoRepository,
        EmpresaRepository empresaRepository
    ) {
        this.loteResiduoRepository = loteResiduoRepository;
        this.empresaRepository = empresaRepository;
    }

    @Transactional(readOnly = true)
    public BalancoMassaResponse calcularBalancoMassa(
        Long empresaId,
        LocalDate dataInicio,
        LocalDate dataFim
    ) {
        if (empresaId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ID da empresa é obrigatório.");
        }
        if (dataInicio != null && dataFim != null && dataInicio.isAfter(dataFim)) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "A data inicial não pode ser posterior à data final."
            );
        }

        Empresa empresa = empresaRepository.findById(empresaId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Empresa não encontrada com o ID: " + empresaId
            ));

        Specification<LoteResiduo> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("empresa").get("id"), empresaId));

            if (dataInicio != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("dataRecepcao"), dataInicio));
            }
            if (dataFim != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("dataRecepcao"), dataFim));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };

        List<LoteResiduo> lotes = loteResiduoRepository.findAll(spec);

        Map<CategoriaMaterial, AcumuladorCategoria> mapa = new EnumMap<>(CategoriaMaterial.class);
        for (CategoriaMaterial cat : CategoriaMaterial.values()) {
            mapa.put(cat, new AcumuladorCategoria());
        }

        BigDecimal totalEntradas = BigDecimal.ZERO;
        BigDecimal totalEstoque = BigDecimal.ZERO;
        BigDecimal totalProcessamento = BigDecimal.ZERO;
        BigDecimal totalDestinado = BigDecimal.ZERO;
        BigDecimal totalPerdas = BigDecimal.ZERO;

        for (LoteResiduo lote : lotes) {
            CategoriaMaterial cat = lote.getCategoriaMaterial() != null
                ? lote.getCategoriaMaterial()
                : CategoriaMaterial.OUTROS;

            BigDecimal entrada = lote.getPesoKg() != null ? lote.getPesoKg() : BigDecimal.ZERO;
            AcumuladorCategoria acc = mapa.get(cat);
            acc.entradas = acc.entradas.add(entrada);
            totalEntradas = totalEntradas.add(entrada);

            StatusLote status = lote.getStatus();
            if (status == StatusLote.EM_ESTOQUE) {
                acc.estoque = acc.estoque.add(entrada);
                totalEstoque = totalEstoque.add(entrada);
            } else if (status == StatusLote.EM_PROCESSAMENTO) {
                acc.processamento = acc.processamento.add(entrada);
                totalProcessamento = totalProcessamento.add(entrada);
            } else if (status == StatusLote.DESTINADO) {
                acc.destinado = acc.destinado.add(entrada);
                totalDestinado = totalDestinado.add(entrada);
            } else {
                acc.perdas = acc.perdas.add(entrada);
                totalPerdas = totalPerdas.add(entrada);
            }
        }

        if (dataInicio == null && dataFim == null && empresa.getTotalKgDescartado() != null) {
            BigDecimal diferencaHistorica = empresa.getTotalKgDescartado().subtract(totalEntradas);
            if (diferencaHistorica.compareTo(BigDecimal.ZERO) > 0) {
                totalEntradas = empresa.getTotalKgDescartado();
                totalPerdas = totalPerdas.add(diferencaHistorica);
            }
        }

        List<ItemInventarioCategoriaDTO> itens = new ArrayList<>();
        for (CategoriaMaterial cat : CategoriaMaterial.values()) {
            AcumuladorCategoria acc = mapa.get(cat);
            if (acc.entradas.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal inventario = acc.estoque.add(acc.processamento);
                itens.add(new ItemInventarioCategoriaDTO(
                    cat,
                    escalaKg(acc.entradas),
                    escalaKg(acc.estoque),
                    escalaKg(acc.processamento),
                    escalaKg(inventario),
                    escalaKg(acc.destinado),
                    escalaKg(acc.perdas)
                ));
            }
        }

        BigDecimal totalInventario = totalEstoque.add(totalProcessamento);
        BigDecimal diferencaAuditoria = totalEntradas.subtract(
            totalDestinado.add(totalInventario).add(totalPerdas)
        );

        BigDecimal taxaAproveitamento = totalEntradas.compareTo(BigDecimal.ZERO) > 0
            ? totalDestinado.multiply(BigDecimal.valueOf(100))
                .divide(totalEntradas, 2, RoundingMode.HALF_UP)
            : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        return new BalancoMassaResponse(
            empresa.getId(),
            empresa.getNome(),
            dataInicio,
            dataFim,
            escalaKg(totalEntradas),
            escalaKg(totalEstoque),
            escalaKg(totalProcessamento),
            escalaKg(totalInventario),
            escalaKg(totalDestinado),
            escalaKg(totalPerdas),
            escalaKg(diferencaAuditoria),
            taxaAproveitamento,
            itens
        );
    }

    private BigDecimal escalaKg(BigDecimal valor) {
        return valor.setScale(3, RoundingMode.HALF_UP);
    }

    private static class AcumuladorCategoria {
        BigDecimal entradas = BigDecimal.ZERO;
        BigDecimal estoque = BigDecimal.ZERO;
        BigDecimal processamento = BigDecimal.ZERO;
        BigDecimal destinado = BigDecimal.ZERO;
        BigDecimal perdas = BigDecimal.ZERO;
    }
}