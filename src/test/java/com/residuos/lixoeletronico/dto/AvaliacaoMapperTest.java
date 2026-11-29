package com.residuos.lixoeletronico.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.residuos.lixoeletronico.dto.avaliacao.AvaliacaoCreateRequest;
import com.residuos.lixoeletronico.dto.avaliacao.AvaliacaoMapper;
import com.residuos.lixoeletronico.dto.avaliacao.AvaliacaoResponse;
import com.residuos.lixoeletronico.model.Avaliacao;
import com.residuos.lixoeletronico.model.Empresa;
import com.residuos.lixoeletronico.model.Usuario;

class AvaliacaoMapperTest {

    @Test
    @DisplayName(
        "Deve converter AvaliacaoCreateRequest para entidade Avaliacao fazendo trim nos textos"
    )
    void deveConverterCreateRequestParaEntidade() {
        Empresa empresa = new Empresa(
            1L,
            "CODEL Reciclagem",
            "codel123",
            "contato@codel.com"
        );
        Usuario usuario = criarUsuario(7L, "Ana Paula");
        AvaliacaoCreateRequest request = new AvaliacaoCreateRequest(
            7L,
            "  Ana Paula  ",
            5,
            "  Local super organizado!  "
        );

        Avaliacao avaliacao = AvaliacaoMapper.toEntity(
            request,
            empresa,
            usuario
        );

        assertNotNull(avaliacao);
        assertEquals(empresa, avaliacao.getEmpresa());
        assertEquals(usuario, avaliacao.getUsuario());
        assertEquals("Ana Paula", avaliacao.getNomeUsuario());
        assertEquals(5, avaliacao.getNota());
        assertEquals("Local super organizado!", avaliacao.getComentario());
    }

    @Test
    @DisplayName(
        "Deve usar nome do Usuario quando nomeUsuario no request for omitido e converter comentário em branco para null"
    )
    void deveUsarNomeDoUsuarioELimparComentarioEmBranco() {
        Empresa empresa = new Empresa(
            1L,
            "CODEL Reciclagem",
            "codel123",
            "contato@codel.com"
        );
        Usuario usuario = criarUsuario(8L, "João Silva");
        AvaliacaoCreateRequest request = new AvaliacaoCreateRequest(
            8L,
            4,
            "   "
        );

        Avaliacao avaliacao = AvaliacaoMapper.toEntity(
            request,
            empresa,
            usuario
        );

        assertNotNull(avaliacao);
        assertEquals("João Silva", avaliacao.getNomeUsuario());
        assertNull(avaliacao.getComentario());
    }

    @Test
    @DisplayName(
        "Deve converter entidade Avaliacao para AvaliacaoResponse incluindo usuarioId"
    )
    void deveConverterEntidadeParaResponse() {
        Empresa empresa = new Empresa(
            3L,
            "EcoPonto",
            "senha123",
            "eco@ponto.com"
        );
        Usuario usuario = criarUsuario(9L, "Lucas");
        Avaliacao avaliacao = new Avaliacao(
            empresa,
            usuario,
            "Lucas",
            4,
            "Bom atendimento"
        );
        avaliacao.setId(15L);

        AvaliacaoResponse response = AvaliacaoMapper.toResponse(avaliacao);

        assertNotNull(response);
        assertEquals(15L, response.id());
        assertEquals(3L, response.empresaId());
        assertEquals(9L, response.usuarioId());
        assertEquals("Lucas", response.nomeUsuario());
        assertEquals(4, response.nota());
        assertEquals("Bom atendimento", response.comentario());
    }

    @Test
    @DisplayName("Deve validar intervalo de nota (1 a 5) na entidade Avaliacao")
    void deveRejeitarNotaForaDoIntervaloNaEntidade() {
        Empresa empresa = new Empresa(
            1L,
            "EcoPonto",
            "senha123",
            "eco@ponto.com"
        );

        assertThrows(IllegalArgumentException.class, () ->
            new Avaliacao(empresa, "Lucas", 0, "Inválida")
        );
        assertThrows(IllegalArgumentException.class, () ->
            new Avaliacao(empresa, "Lucas", 6, "Inválida")
        );
        assertThrows(IllegalArgumentException.class, () ->
            new Avaliacao(empresa, "Lucas", null, "Inválida")
        );
    }

    @Test
    @DisplayName("Deve tratar argumentos nulos com segurança")
    void deveTratarNulosComSeguranca() {
        assertNull(
            AvaliacaoMapper.toEntity(null, new Empresa(), new Usuario())
        );
        assertNull(AvaliacaoMapper.toResponse(null));
    }

    private static Usuario criarUsuario(Long id, String nome) {
        Usuario u = new Usuario();
        u.setId(id);
        u.setNome(nome);
        u.setEmail(nome.toLowerCase().replace(" ", ".") + "@email.com");
        u.setSenha("123456");
        return u;
    }
}