package com.residuos.lixoeletronico.dto.usuario;

import com.residuos.lixoeletronico.model.enums.StatusLote;
import java.time.LocalDate;

public record ItemHistoricoDTO(
    String material,
    double pesoKg,
    String nomeEmpresaDestino,
    LocalDate dataDescarte,
    StatusLote status
) {
    public ItemHistoricoDTO(
        String material,
        double pesoKg,
        String nomeEmpresaDestino,
        LocalDate dataDescarte
    ) {
        this(material, pesoKg, nomeEmpresaDestino, dataDescarte, null);
    }
}