package com.residuos.lixoeletronico.dto.empresa;

import java.util.List;

public record BuscaEmpresasResponse(
        List<EmpresaProximaResponse> empresas,
        boolean localizacaoUsuarioDisponivel,
        String avisoLocalizacao,
        long totalCadastradas
) {}