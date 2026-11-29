package com.residuos.lixoeletronico.dto.avaliacao;

import com.residuos.lixoeletronico.model.Avaliacao;
import com.residuos.lixoeletronico.model.Empresa;
import com.residuos.lixoeletronico.model.Usuario;

public final class AvaliacaoMapper {

    private AvaliacaoMapper() {
    }

    public static Avaliacao toEntity(AvaliacaoCreateRequest request, Empresa empresa, Usuario usuario) {
        if (request == null || usuario == null) {
            return null;
        }

        String comentarioLimpo = request.comentario() != null && !request.comentario().isBlank()
                ? request.comentario().trim()
                : null;

        return new Avaliacao(empresa, usuario, request.nota(), comentarioLimpo);
    }

    public static AvaliacaoResponse toResponse(Avaliacao avaliacao) {
        if (avaliacao == null) {
            return null;
        }

        return new AvaliacaoResponse(
                avaliacao.getId(),
                avaliacao.getEmpresa() != null ? avaliacao.getEmpresa().getId() : null,
                avaliacao.getNomeUsuario(),
                avaliacao.getNota(),
                avaliacao.getComentario(),
                avaliacao.getCriadoEm()
        );
    }
}
