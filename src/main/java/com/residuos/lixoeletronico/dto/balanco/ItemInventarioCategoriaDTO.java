package com.residuos.lixoeletronico.dto.balanco;

import com.residuos.lixoeletronico.model.enums.CategoriaMaterial;
import java.math.BigDecimal;

public record ItemInventarioCategoriaDTO(
    CategoriaMaterial categoria,
    BigDecimal entradasKg,
    BigDecimal emEstoqueKg,
    BigDecimal emProcessamentoKg,
    BigDecimal inventarioAtualKg,
    BigDecimal destinadoKg,
    BigDecimal perdasKg
) {}