package com.residuos.lixoeletronico.service;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.residuos.lixoeletronico.dto.avaliacao.AvaliacaoCreateRequest;
import com.residuos.lixoeletronico.dto.avaliacao.AvaliacaoResponse;
import com.residuos.lixoeletronico.dto.avaliacao.CentroAvaliavelResponse;
import com.residuos.lixoeletronico.dto.avaliacao.ResumoAvaliacaoResponse;
import com.residuos.lixoeletronico.model.Avaliacao;
import com.residuos.lixoeletronico.model.Empresa;
import com.residuos.lixoeletronico.model.Usuario;
import com.residuos.lixoeletronico.repository.AvaliacaoRepository;
import com.residuos.lixoeletronico.repository.EmpresaRepository;
import com.residuos.lixoeletronico.repository.LoteResiduoRepository;
import com.residuos.lixoeletronico.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class AvaliacaoServiceTest {

    @Mock
    private AvaliacaoRepository avaliacaoRepository;

    @Mock
    private EmpresaRepository empresaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private LoteResiduoRepository loteResiduoRepository;

    @InjectMocks
    private AvaliacaoService service;

    @Test
    @DisplayName(
        "Deve registrar avaliação com sucesso quando usuário foi recepcionado pelo centro e ainda não avaliou"
    )
    void deveRegistrarAvaliacaoComSucesso() {
        Empresa empresa = new Empresa(
            1L,
            "CODEL Reciclagem",
            "codel123",
            "contato@codel.com"
        );
        Usuario usuario = criarUsuario(10L, "Mariana Oliveira");
        AvaliacaoCreateRequest request = new AvaliacaoCreateRequest(
            10L,
            5,
            "Excelente organização e atendimento."
        );

        when(empresaRepository.findById(1L)).thenReturn(Optional.of(empresa));
        when(usuarioRepository.findById(10L)).thenReturn(Optional.of(usuario));
        when(
            loteResiduoRepository.existsByEmpresaIdAndUsuarioId(1L, 10L)
        ).thenReturn(true);
        when(
            avaliacaoRepository.existsByEmpresaIdAndUsuarioId(1L, 10L)
        ).thenReturn(false);
        when(avaliacaoRepository.save(any(Avaliacao.class))).thenAnswer(
            invocation -> {
                Avaliacao a = invocation.getArgument(0);
                a.setId(50L);
                return a;
            }
        );

        AvaliacaoResponse response = service.registrarAvaliacao(1L, request);

        assertNotNull(response);
        assertEquals(50L, response.id());
        assertEquals(1L, response.empresaId());
        assertEquals(10L, response.usuarioId());
        assertEquals("Mariana Oliveira", response.nomeUsuario());
        assertEquals(5, response.nota());
        assertEquals(
            "Excelente organização e atendimento.",
            response.comentario()
        );
        verify(avaliacaoRepository, times(1)).save(any(Avaliacao.class));
    }

    @Test
    @DisplayName("Deve registrar avaliação com nota mínima (1) e comentário nulo")
    void deveRegistrarAvaliacaoComNotaMinimaESemComentario() {
        Empresa empresa = new Empresa(
            1L,
            "CODEL Reciclagem",
            "codel123",
            "contato@codel.com"
        );
        Usuario usuario = criarUsuario(8L, "Gianluca");
        AvaliacaoCreateRequest request = new AvaliacaoCreateRequest(
            8L,
            1,
            null
        );

        when(empresaRepository.findById(1L)).thenReturn(Optional.of(empresa));
        when(usuarioRepository.findById(8L)).thenReturn(Optional.of(usuario));
        when(
            loteResiduoRepository.existsByEmpresaIdAndUsuarioId(1L, 8L)
        ).thenReturn(true);
        when(
            avaliacaoRepository.existsByEmpresaIdAndUsuarioId(1L, 8L)
        ).thenReturn(false);
        when(avaliacaoRepository.save(any(Avaliacao.class))).thenAnswer(
            invocation -> {
                Avaliacao a = invocation.getArgument(0);
                a.setId(51L);
                return a;
            }
        );

        AvaliacaoResponse response = service.registrarAvaliacao(1L, request);

        assertEquals(51L, response.id());
        assertEquals(1L, response.empresaId());
        assertEquals("Gianluca", response.nomeUsuario());
        assertEquals(1, response.nota());
        assertNull(response.comentario());
        verify(avaliacaoRepository, times(1)).save(any(Avaliacao.class));
    }

    @Test
    @DisplayName(
        "Deve lançar 403 Forbidden quando usuário não tiver recepção registrada no centro de coleta"
    )
    void deveLancarForbiddenQuandoUsuarioNaoRecepcionadoPeloCentro() {
        Empresa empresa = new Empresa(
            1L,
            "CODEL Reciclagem",
            "codel123",
            "contato@codel.com"
        );
        Usuario usuario = criarUsuario(10L, "Mariana Oliveira");
        AvaliacaoCreateRequest request = new AvaliacaoCreateRequest(
            10L,
            5,
            "Tentativa sem visita"
        );

        when(empresaRepository.findById(1L)).thenReturn(Optional.of(empresa));
        when(usuarioRepository.findById(10L)).thenReturn(Optional.of(usuario));
        when(
            loteResiduoRepository.existsByEmpresaIdAndUsuarioId(1L, 10L)
        ).thenReturn(false);

        ResponseStatusException ex = assertThrows(
            ResponseStatusException.class,
            () -> service.registrarAvaliacao(1L, request)
        );

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
        verify(avaliacaoRepository, never()).save(any());
    }

    @Test
    @DisplayName(
        "Deve lançar 409 Conflict quando usuário tentar avaliar o mesmo centro mais de uma vez"
    )
    void deveLancarConflictQuandoUsuarioJaAvaliouCentro() {
        Empresa empresa = new Empresa(
            1L,
            "CODEL Reciclagem",
            "codel123",
            "contato@codel.com"
        );
        Usuario usuario = criarUsuario(10L, "Mariana Oliveira");
        AvaliacaoCreateRequest request = new AvaliacaoCreateRequest(
            10L,
            4,
            "Segunda avaliação"
        );

        when(empresaRepository.findById(1L)).thenReturn(Optional.of(empresa));
        when(usuarioRepository.findById(10L)).thenReturn(Optional.of(usuario));
        when(
            loteResiduoRepository.existsByEmpresaIdAndUsuarioId(1L, 10L)
        ).thenReturn(true);
        when(
            avaliacaoRepository.existsByEmpresaIdAndUsuarioId(1L, 10L)
        ).thenReturn(true);

        ResponseStatusException ex = assertThrows(
            ResponseStatusException.class,
            () -> service.registrarAvaliacao(1L, request)
        );

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(avaliacaoRepository, never()).save(any());
    }

    @Test
    @DisplayName(
        "Deve lançar 404 Not Found ao tentar avaliar empresa inexistente"
    )
    void deveLancarNotFoundAoAvaliarEmpresaInexistente() {
        AvaliacaoCreateRequest request = new AvaliacaoCreateRequest(
            10L,
            5,
            "Ótimo"
        );
        when(empresaRepository.findById(999L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(
            ResponseStatusException.class,
            () -> service.registrarAvaliacao(999L, request)
        );

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(avaliacaoRepository, never()).save(any());
    }

    @Test
    @DisplayName(
        "Deve lançar 404 Not Found ao tentar avaliar com usuário inexistente"
    )
    void deveLancarNotFoundQuandoUsuarioNaoExiste() {
        Empresa empresa = new Empresa(
            1L,
            "CODEL Reciclagem",
            "codel123",
            "contato@codel.com"
        );
        AvaliacaoCreateRequest request = new AvaliacaoCreateRequest(
            999L,
            5,
            "Ótimo"
        );

        when(empresaRepository.findById(1L)).thenReturn(Optional.of(empresa));
        when(usuarioRepository.findById(999L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(
            ResponseStatusException.class,
            () -> service.registrarAvaliacao(1L, request)
        );

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(avaliacaoRepository, never()).save(any());
    }

    @Test
    @DisplayName(
        "Deve obter resumo com média arredondada e lista de avaliações"
    )
    void deveObterResumoAvaliacoesComSucesso() {
        Empresa empresa = new Empresa(
            1L,
            "CODEL Reciclagem",
            "codel123",
            "contato@codel.com"
        );
        Avaliacao av1 = new Avaliacao(empresa, "Mariana", 5, "Muito bom");
        av1.setId(1L);
        Avaliacao av2 = new Avaliacao(empresa, "Carlos", 4, "Bom");
        av2.setId(2L);

        when(empresaRepository.existsById(1L)).thenReturn(true);
        when(avaliacaoRepository.countByEmpresaId(1L)).thenReturn(2L);
        when(avaliacaoRepository.calcularMediaNotasPorEmpresa(1L)).thenReturn(
            4.6666
        );
        when(
            avaliacaoRepository.findByEmpresaIdOrderByCriadoEmDescIdDesc(1L)
        ).thenReturn(List.of(av1, av2));

        ResumoAvaliacaoResponse resumo = service.obterResumoAvaliacoes(1L);

        assertEquals(1L, resumo.empresaId());
        assertEquals(4.7, resumo.mediaNota());
        assertEquals(2L, resumo.totalAvaliacoes());
        assertEquals(2, resumo.avaliacoes().size());
        assertEquals("Mariana", resumo.avaliacoes().get(0).nomeUsuario());
    }

    @Test
    @DisplayName("Deve retornar resumo com 1 avaliação preservando nota exata")
    void deveObterResumoComUmaUnicaAvaliacao() {
        Empresa empresa = new Empresa(
            1L,
            "CODEL Reciclagem",
            "codel123",
            "contato@codel.com"
        );
        Avaliacao av = new Avaliacao(
            empresa,
            "Gianluca",
            3,
            "Atendimento rápido"
        );
        av.setId(10L);

        when(empresaRepository.existsById(1L)).thenReturn(true);
        when(avaliacaoRepository.countByEmpresaId(1L)).thenReturn(1L);
        when(avaliacaoRepository.calcularMediaNotasPorEmpresa(1L)).thenReturn(
            3.0
        );
        when(
            avaliacaoRepository.findByEmpresaIdOrderByCriadoEmDescIdDesc(1L)
        ).thenReturn(List.of(av));

        ResumoAvaliacaoResponse resumo = service.obterResumoAvaliacoes(1L);

        assertEquals(1L, resumo.empresaId());
        assertEquals(3.0, resumo.mediaNota());
        assertEquals(1L, resumo.totalAvaliacoes());
        assertEquals(1, resumo.avaliacoes().size());
        assertEquals(3, resumo.avaliacoes().get(0).nota());
    }

    @Test
    @DisplayName(
        "Deve retornar média 0.0 quando empresa ainda não tiver avaliações"
    )
    void deveRetornarMediaZeroQuandoSemAvaliacoes() {
        when(empresaRepository.existsById(1L)).thenReturn(true);
        when(avaliacaoRepository.countByEmpresaId(1L)).thenReturn(0L);
        when(
            avaliacaoRepository.findByEmpresaIdOrderByCriadoEmDescIdDesc(1L)
        ).thenReturn(List.of());

        ResumoAvaliacaoResponse resumo = service.obterResumoAvaliacoes(1L);

        assertEquals(0.0, resumo.mediaNota());
        assertEquals(0L, resumo.totalAvaliacoes());
        assertTrue(resumo.avaliacoes().isEmpty());
        verify(avaliacaoRepository, never()).calcularMediaNotasPorEmpresa(
            any()
        );
    }

    @Test
    @DisplayName("Deve lançar 404 Not Found ao consultar resumo de empresa inexistente")
    void deveLancarNotFoundAoObterResumoDeEmpresaInexistente() {
        when(empresaRepository.existsById(999L)).thenReturn(false);

        ResponseStatusException ex = assertThrows(
            ResponseStatusException.class,
            () -> service.obterResumoAvaliacoes(999L)
        );

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(avaliacaoRepository, never()).countByEmpresaId(any());
        verify(avaliacaoRepository, never()).findByEmpresaIdOrderByCriadoEmDescIdDesc(any());
    }

    @Test
    @DisplayName(
        "Deve listar centros avaliáveis para o usuário indicando quais já foram avaliados"
    )
    void deveListarCentrosAvaliaveisPorUsuario() {
        Empresa codel = new Empresa(
            1L,
            "CODEL Reciclagem",
            "123",
            "codel@email.com"
        );
        Usuario usuario = criarUsuario(10L, "Mariana");
        Avaliacao av = new Avaliacao(codel, usuario, "Mariana", 5, "Top");

        when(usuarioRepository.existsById(10L)).thenReturn(true);
        when(avaliacaoRepository.findByUsuarioId(10L)).thenReturn(List.of(av));
        when(
            loteResiduoRepository.listarResumoCentrosRecepcionadosPorUsuario(
                10L
            )
        ).thenReturn(
            List.of(
                new Object[] { 1L, "CODEL Reciclagem", 2L },
                new Object[] { 2L, "EcoPonto Centro", 1L }
            )
        );

        List<CentroAvaliavelResponse> centros =
            service.listarCentrosAvaliaveisPorUsuario(10L);

        assertEquals(2, centros.size());
        assertTrue(centros.get(0).jaAvaliado());
        assertEquals(5, centros.get(0).notaUsuario());
        assertEquals(2L, centros.get(0).totalRecepcoesDoUsuario());

        assertFalse(centros.get(1).jaAvaliado());
        assertNull(centros.get(1).notaUsuario());
        assertEquals(1L, centros.get(1).totalRecepcoesDoUsuario());
    }

    private static Usuario criarUsuario(Long id, String nome) {
        Usuario u = new Usuario();
        u.setId(id);
        u.setNome(nome);
        u.setEmail("mariana@email.com");
        u.setSenha("123456");
        return u;
    }
}