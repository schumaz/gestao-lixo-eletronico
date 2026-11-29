package com.residuos.lixoeletronico.dto.avaliacao;

import com.residuos.lixoeletronico.model.Avaliacao;
import com.residuos.lixoeletronico.model.Empresa;
import com.residuos.lixoeletronico.model.Usuario;

public final class AvaliacaoMapper {

    private AvaliacaoMapper() {}

<<<<<<< Updated upstream
    public static Avaliacao toEntity(AvaliacaoCreateRequest request, Empresa empresa, Usuario usuario) {
        if (request == null || usuario == null) {
=======
    public static Avaliacao toEntity(
        AvaliacaoCreateRequest request,
        Empresa empresa,
        Usuario usuario
    ) {
        if (request == null) {
>>>>>>> Stashed changes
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

<<<<<<< Updated upstream
        return new Avaliacao(empresa, usuario, request.nota(), comentarioLimpo);
=======
        return new Avaliacao(
            empresa,
            usuario,
            nomeExibicao,
            request.nota(),
            comentarioLimpo
        );
>>>>>>> Stashed changes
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
