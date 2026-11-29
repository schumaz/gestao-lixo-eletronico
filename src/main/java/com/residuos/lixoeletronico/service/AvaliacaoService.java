package com.residuos.lixoeletronico.service;

import com.residuos.lixoeletronico.dto.avaliacao.AvaliacaoCreateRequest;
import com.residuos.lixoeletronico.dto.avaliacao.AvaliacaoMapper;
import com.residuos.lixoeletronico.dto.avaliacao.AvaliacaoResponse;
import com.residuos.lixoeletronico.dto.avaliacao.ResumoAvaliacaoResponse;
import com.residuos.lixoeletronico.model.Avaliacao;
import com.residuos.lixoeletronico.model.Empresa;
import com.residuos.lixoeletronico.model.Usuario;
import com.residuos.lixoeletronico.repository.AvaliacaoRepository;
import com.residuos.lixoeletronico.repository.EmpresaRepository;
import com.residuos.lixoeletronico.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

@Service
public class AvaliacaoService {

    private final AvaliacaoRepository avaliacaoRepository;
    private final EmpresaRepository empresaRepository;
    private final UsuarioRepository usuarioRepository;

    public AvaliacaoService(
            AvaliacaoRepository avaliacaoRepository,
            EmpresaRepository empresaRepository,
            UsuarioRepository usuarioRepository
    ) {
        this.avaliacaoRepository = avaliacaoRepository;
        this.empresaRepository = empresaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public AvaliacaoResponse registrarAvaliacao(Long empresaId, AvaliacaoCreateRequest request) {
        Empresa empresa = empresaRepository.findById(empresaId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Empresa não encontrada com o ID: " + empresaId));
        Usuario usuario = usuarioRepository.findById(request.usuarioId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuário não encontrado com o ID: " + request.usuarioId()
                ));

        Optional<Avaliacao> existente = avaliacaoRepository.findByEmpresaIdAndUsuarioId(empresaId, usuario.getId());
        Avaliacao avaliacao;
        if (existente.isPresent()) {
            avaliacao = existente.get();
            String comentario = request.comentario() != null && !request.comentario().isBlank()
                    ? request.comentario().trim()
                    : null;
            avaliacao.atualizar(usuario, request.nota(), comentario);
        } else {
            avaliacao = AvaliacaoMapper.toEntity(request, empresa, usuario);
        }
        Avaliacao salva = avaliacaoRepository.save(avaliacao);

        return AvaliacaoMapper.toResponse(salva);
    }

    @Transactional(readOnly = true)
    public ResumoAvaliacaoResponse obterResumoAvaliacoes(Long empresaId) {
        if (!empresaRepository.existsById(empresaId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Empresa não encontrada com o ID: " + empresaId);
        }

        long total = avaliacaoRepository.countByEmpresaId(empresaId);
        double mediaArredondada = 0.0;
        if (total > 0) {
            Double mediaBruta = avaliacaoRepository.calcularMediaNotasPorEmpresa(empresaId);
            if (mediaBruta != null) {
                mediaArredondada = BigDecimal.valueOf(mediaBruta)
                        .setScale(1, RoundingMode.HALF_UP)
                        .doubleValue();
            }
        }

        List<AvaliacaoResponse> avaliacoes = avaliacaoRepository.findByEmpresaIdOrderByCriadoEmDescIdDesc(empresaId)
                .stream()
                .map(AvaliacaoMapper::toResponse)
                .toList();

        return new ResumoAvaliacaoResponse(empresaId, mediaArredondada, total, avaliacoes);
    }
}
