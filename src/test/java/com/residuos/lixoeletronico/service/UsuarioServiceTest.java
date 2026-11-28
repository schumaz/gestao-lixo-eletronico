package com.residuos.lixoeletronico.service;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.residuos.lixoeletronico.dto.usuario.ItemHistoricoDTO;
import com.residuos.lixoeletronico.model.Usuario;
import com.residuos.lixoeletronico.model.enums.CategoriaMaterial;
import com.residuos.lixoeletronico.model.enums.StatusLote;
import com.residuos.lixoeletronico.repository.EmpresaRepository;
import com.residuos.lixoeletronico.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private EmpresaRepository empresaRepository;

    @Mock
    private LoteResiduoService loteResiduoService;

    @InjectMocks
    private UsuarioService usuarioService;

    private Usuario usuarioMock;

    @BeforeEach
    void setUp() {
        usuarioMock = new Usuario();
        usuarioMock.setId(1L);
        usuarioMock.setNome("Gianluca Agostinho");
        usuarioMock.setEmail("gianluca@email.com");
    }

    @Test
    @DisplayName("Deve retornar a lista de todos os usuários cadastrados")
    void deveListarTodosOsUsuarios() {
        when(usuarioRepository.findAll()).thenReturn(List.of(usuarioMock));

        var resultado = usuarioService.listarTodos();

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(usuarioRepository, times(1)).findAll();
        verifyNoInteractions(empresaRepository);
    }

    @Test
    @DisplayName("Deve buscar entidade Usuario por ID quando existir")
    void deveBuscarUsuarioPorIdComSucesso() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuarioMock));

        Usuario resultado = usuarioService.buscarPorId(1L);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertEquals("Gianluca Agostinho", resultado.getNome());
        assertEquals("gianluca@email.com", resultado.getEmail());
        verify(usuarioRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Deve buscar UsuarioResponse por ID quando existir")
    void deveBuscarResponsePorIdComSucesso() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuarioMock));

        var resultado = usuarioService.buscarResponsePorId(1L);

        assertNotNull(resultado);
        verify(usuarioRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Deve lançar 404 NOT_FOUND ao buscar ID inexistente")
    void deveLancar404QuandoIdNaoEncontrado() {
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> usuarioService.buscarResponsePorId(99L));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(usuarioRepository, times(1)).findById(99L);
    }

    @Test
    @DisplayName("Deve normalizar e-mail (trim e lowercase) e retornar UsuarioResponse")
    void deveBuscarResponsePorEmailComSucesso() {
        when(usuarioRepository.findByEmailIgnoreCase("gianluca@email.com"))
                .thenReturn(Optional.of(usuarioMock));

        var resultado = usuarioService.buscarResponsePorEmail("  GIANLUCA@EMAIL.COM  ");

        assertNotNull(resultado);
        verify(usuarioRepository, times(1)).findByEmailIgnoreCase("gianluca@email.com");
    }

    @Test
    @DisplayName("Deve lançar 400 BAD_REQUEST quando e-mail for nulo ou em branco")
    void deveLancar400QuandoEmailInvalido() {
        ResponseStatusException exBranco = assertThrows(ResponseStatusException.class,
                () -> usuarioService.buscarResponsePorEmail("   "));
        ResponseStatusException exNulo = assertThrows(ResponseStatusException.class,
                () -> usuarioService.buscarResponsePorEmail(null));

        assertEquals(HttpStatus.BAD_REQUEST, exBranco.getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST, exNulo.getStatusCode());
        verifyNoInteractions(usuarioRepository);
    }

    @Test
    @DisplayName("Deve lançar 404 NOT_FOUND quando e-mail não estiver cadastrado")
    void deveLancar404QuandoEmailNaoEncontrado() {
        when(usuarioRepository.findByEmailIgnoreCase("inexistente@email.com"))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> usuarioService.buscarResponsePorEmail("inexistente@email.com"));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(usuarioRepository, times(1)).findByEmailIgnoreCase("inexistente@email.com");
    }

    @Test
    @DisplayName("Deve montar perfil completo com métricas zeradas quando histórico estiver vazio")
    void deveBuscarPerfilCompletoComHistoricoVazio() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuarioMock));
        when(loteResiduoService.listarHistoricoPorUsuario(1L)).thenReturn(Collections.emptyList());
        when(loteResiduoService.calcularTotalKg(Collections.emptyList())).thenReturn(0.0);
        when(loteResiduoService.obterMaterialMaisDescartado(Collections.emptyList())).thenReturn("-");

        var perfil = usuarioService.buscarPerfilCompletoPorId(1L);

        assertNotNull(perfil);
        verify(loteResiduoService, times(1)).listarHistoricoPorUsuario(1L);
        verify(loteResiduoService, times(1)).calcularTotalKg(Collections.emptyList());
        verify(loteResiduoService, times(1)).obterMaterialMaisDescartado(Collections.emptyList());
    }

    @Test
    @DisplayName("Deve montar perfil completo formatando data e empresa do último depósito")
    void deveBuscarPerfilCompletoComHistoricoPreenchido() {
        ItemHistoricoDTO ultimoItem = mock(ItemHistoricoDTO.class);
        when(ultimoItem.dataDescarte()).thenReturn(LocalDate.of(2026, 11, 20));
        when(ultimoItem.nomeEmpresaDestino()).thenReturn("Codel Reciclagem");

        List<ItemHistoricoDTO> historico = List.of(ultimoItem);

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuarioMock));
        when(loteResiduoService.listarHistoricoPorUsuario(1L)).thenReturn(historico);
        when(loteResiduoService.calcularTotalKg(historico)).thenReturn(15.5);
        when(loteResiduoService.obterMaterialMaisDescartado(historico)).thenReturn("Computadores");

        var perfil = usuarioService.buscarPerfilCompletoPorId(1L);

        assertNotNull(perfil);
        verify(ultimoItem, times(2)).dataDescarte();
        verify(ultimoItem, times(1)).nomeEmpresaDestino();
        verify(loteResiduoService, times(1)).calcularTotalKg(historico);
        verify(loteResiduoService, times(1)).obterMaterialMaisDescartado(historico);
    }

    @Test
    @DisplayName("Deve listar histórico filtrado por categoria e período validando existência do usuário")
    void deveListarHistoricoComFiltros() {
        LocalDate inicio = LocalDate.of(2026, 11, 1);
        LocalDate fim = LocalDate.of(2026, 11, 28);
        ItemHistoricoDTO item = new ItemHistoricoDTO(
                "INFORMATICA",
                10.0,
                "CODEL Reciclagem",
                LocalDate.of(2026, 11, 20),
                StatusLote.EM_PROCESSAMENTO
        );

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuarioMock));
        when(loteResiduoService.listarHistoricoPorUsuario(1L, CategoriaMaterial.INFORMATICA, inicio, fim))
                .thenReturn(List.of(item));

        List<ItemHistoricoDTO> resultado = usuarioService.listarHistorico(
                1L,
                CategoriaMaterial.INFORMATICA,
                inicio,
                fim
        );

        assertEquals(1, resultado.size());
        assertEquals(StatusLote.EM_PROCESSAMENTO, resultado.get(0).status());
        verify(loteResiduoService, times(1))
                .listarHistoricoPorUsuario(1L, CategoriaMaterial.INFORMATICA, inicio, fim);
    }

    @Test
    @DisplayName("Deve buscar perfil completo com filtros delegando para listagem filtrada de histórico")
    void deveBuscarPerfilCompletoComFiltros() {
        LocalDate inicio = LocalDate.of(2026, 11, 1);
        LocalDate fim = LocalDate.of(2026, 11, 28);
        ItemHistoricoDTO item = new ItemHistoricoDTO(
                "PILHAS_BATERIAS",
                3.5,
                "EcoPonto",
                LocalDate.of(2026, 11, 15),
                StatusLote.DESTINADO
        );
        List<ItemHistoricoDTO> historico = List.of(item);

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuarioMock));
        when(loteResiduoService.listarHistoricoPorUsuario(1L, CategoriaMaterial.PILHAS_BATERIAS, inicio, fim))
                .thenReturn(historico);
        when(loteResiduoService.calcularTotalKg(historico)).thenReturn(3.5);
        when(loteResiduoService.obterMaterialMaisDescartado(historico)).thenReturn("PILHAS_BATERIAS");

        var perfil = usuarioService.buscarPerfilCompletoPorId(
                1L,
                CategoriaMaterial.PILHAS_BATERIAS,
                inicio,
                fim
        );

        assertNotNull(perfil);
        assertEquals(1, perfil.historico().size());
        assertEquals(StatusLote.DESTINADO, perfil.historico().get(0).status());
        assertEquals(3.5, perfil.totalKgDescartado());
    }

    @Test
    @DisplayName("Deve lançar 404 Not Found ao listar histórico de usuário inexistente")
    void deveLancar404AoListarHistoricoDeUsuarioInexistente() {
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> usuarioService.listarHistorico(99L, CategoriaMaterial.INFORMATICA, null, null)
        );

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verifyNoInteractions(loteResiduoService);
    }

    @Test
    @DisplayName("Deve retornar histórico vazio quando LoteResiduoService não estiver configurado")
    void deveRetornarHistoricoVazioSemLoteResiduoService() {
        UsuarioService serviceSemLote = new UsuarioService(usuarioRepository, empresaRepository);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuarioMock));

        List<ItemHistoricoDTO> resultado = serviceSemLote.listarHistorico(
                1L,
                CategoriaMaterial.INFORMATICA,
                LocalDate.now().minusDays(5),
                LocalDate.now()
        );

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());
    }
}