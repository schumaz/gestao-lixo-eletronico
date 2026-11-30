package com.residuos.lixoeletronico.dto.balanco;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record BalancoMassaResponse(
    Long empresaId,
    String nomeEmpresa,
    LocalDate dataInicio,
    LocalDate dataFim,
    BigDecimal totalEntradasKg,
    BigDecimal totalEmEstoqueKg,
    BigDecimal totalEmProcessamentoKg,
    BigDecimal totalInventarioAtualKg,
    BigDecimal totalDestinadoKg,
    BigDecimal totalPerdasKg,
    BigDecimal diferencaAuditoriaKg,
    BigDecimal taxaAproveitamentoPercentual,
    List<ItemInventarioCategoriaDTO> itensPorCategoria
) {}