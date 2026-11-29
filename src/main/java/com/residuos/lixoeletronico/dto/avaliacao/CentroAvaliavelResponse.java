package com.residuos.lixoeletronico.dto.avaliacao;

public record CentroAvaliavelResponse(
    Long empresaId,
    String nomeEmpresa,
    long totalRecepcoesDoUsuario,
    boolean jaAvaliado,
    Integer notaUsuario
) {}
