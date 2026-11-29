package com.residuos.lixoeletronico.dto;

import static org.junit.jupiter.api.Assertions.*;

import com.residuos.lixoeletronico.dto.avaliacao.AvaliacaoCreateRequest;
import com.residuos.lixoeletronico.dto.avaliacao.AvaliacaoMapper;
import com.residuos.lixoeletronico.dto.avaliacao.AvaliacaoResponse;
import com.residuos.lixoeletronico.model.Avaliacao;
import com.residuos.lixoeletronico.model.Empresa;
import com.residuos.lixoeletronico.model.Usuario;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class AvaliacaoMapperTest {

    @Test
    @DisplayName(
        "Deve converter AvaliacaoCreateRequest para entidade Avaliacao fazendo trim nos textos"
    )
    void deveConverterCreateRequestParaEntidade() {
<<<<<<< Updated upstream
        Empresa empresa = new Empresa(1L, "CODEL Reciclagem", "codel123", "contato@codel.com");
        Usuario usuario = usuario("Ana Paula");
        AvaliacaoCreateRequest request = new AvaliacaoCreateRequest(
                1L,
                5,
                "  Local super organizado!  "
        );

        Avaliacao avaliacao = AvaliacaoMapper.toEntity(request, empresa, usuario);
=======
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
>>>>>>> Stashed changes

        assertNotNull(avaliacao);
        assertEquals(empresa, avaliacao.getEmpresa());
        assertEquals(usuario, avaliacao.getUsuario());
        assertEquals("Ana Paula", avaliacao.getNomeUsuario());
        assertEquals(5, avaliacao.getNota());
        assertEquals("Local super organizado!", avaliacao.getComentario());
    }

    @Test
<<<<<<< Updated upstream
    @DisplayName("Deve converter comentário em branco para null no mapper")
    void deveConverterComentarioEmBrancoParaNull() {
        Empresa empresa = new Empresa(1L, "CODEL Reciclagem", "codel123", "contato@codel.com");
        Usuario usuario = usuario("Carlos");
        AvaliacaoCreateRequest request = new AvaliacaoCreateRequest(1L, 4, "   ");

        Avaliacao avaliacao = AvaliacaoMapper.toEntity(request, empresa, usuario);
=======
    @DisplayName(
        "Deve usar nome do Usuario quando nomeUsuario no request estiver vazio"
    )
    void deveUsarNomeDoUsuarioQuandoNomeNoRequestForOmitido() {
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
>>>>>>> Stashed changes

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
<<<<<<< Updated upstream
        assertNull(AvaliacaoMapper.toEntity(null, new Empresa(), new Usuario()));
        assertNull(AvaliacaoMapper.toResponse(null));
    }

    private static Usuario usuario(String nome) {
        Usuario usuario = new Usuario();
        usuario.setNome(nome);
        return usuario;
=======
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
>>>>>>> Stashed changes
    }
}
