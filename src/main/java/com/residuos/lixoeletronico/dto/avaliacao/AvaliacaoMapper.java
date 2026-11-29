package com.residuos.lixoeletronico.dto.avaliacao;

import com.residuos.lixoeletronico.model.Avaliacao;
import com.residuos.lixoeletronico.model.Empresa;
import com.residuos.lixoeletronico.model.Usuario;

public final class AvaliacaoMapper {

    private AvaliacaoMapper() {}

    public static Avaliacao toEntity(
        AvaliacaoCreateRequest request,
        Empresa empresa,
        Usuario usuario
    ) {
        if (request == null) {
            return null;
        }

        String nomeExibicao =
            request.nomeUsuario() != null && !request.nomeUsuario().isBlank()
                ? request.nomeUsuario().trim()
                : usuario != null
                  ? usuario.getNome()
                  : null;

        String comentarioLimpo =
            request.comentario() != null && !request.comentario().isBlank()
                ? request.comentario().trim()
                : null;

        return new Avaliacao(
            empresa,
            usuario,
            nomeExibicao,
            request.nota(),
            comentarioLimpo
        );
    }

    public static AvaliacaoResponse toResponse(Avaliacao avaliacao) {
        if (avaliacao == null) {
            return null;
        }

        return new AvaliacaoResponse(
            avaliacao.getId(),
            avaliacao.getEmpresa() != null
                ? avaliacao.getEmpresa().getId()
                : null,
            avaliacao.getUsuario() != null
                ? avaliacao.getUsuario().getId()
                : null,
            avaliacao.getNomeUsuario(),
            avaliacao.getNota(),
            avaliacao.getComentario(),
            avaliacao.getCriadoEm()
        );
    }
}
