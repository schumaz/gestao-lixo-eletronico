package com.residuos.lixoeletronico.controller;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;

import com.residuos.lixoeletronico.dto.usuario.ItemHistoricoDTO;
import com.residuos.lixoeletronico.model.enums.CategoriaMaterial;
import com.residuos.lixoeletronico.model.enums.StatusLote;
import com.residuos.lixoeletronico.service.UsuarioService;

@ExtendWith(MockitoExtension.class)
class UsuarioControllerTest {

    private MockMvc mockMvc;

    @Mock
    private UsuarioService usuarioService;

    @InjectMocks
    private UsuarioController usuarioController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(usuarioController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("GET /api/usuarios - Deve retornar 200 OK com lista de usuários")
    void deveListarTodosOsUsuarios() throws Exception {
        when(usuarioService.listarTodos()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/usuarios")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(usuarioService, times(1)).listarTodos();
    }

    @Test
    @DisplayName("GET /api/usuarios/{id} - Deve retornar 200 OK quando usuário existir")
    void deveBuscarUsuarioPorId() throws Exception {
        when(usuarioService.buscarResponsePorId(1L)).thenReturn(null);

        mockMvc.perform(get("/api/usuarios/{id}", 1L)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(usuarioService, times(1)).buscarResponsePorId(1L);
    }

    @Test
    @DisplayName("GET /api/usuarios/{id} - Deve retornar 404 Not Found quando ID não existir")
    void deveRetornar404QuandoIdNaoExistir() throws Exception {
        when(usuarioService.buscarResponsePorId(99L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado"));

        mockMvc.perform(get("/api/usuarios/{id}", 99L)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        verify(usuarioService, times(1)).buscarResponsePorId(99L);
    }

    @Test
    @DisplayName("GET /api/usuarios/{id}/perfil - Deve retornar 200 OK com perfil completo")
    void deveBuscarPerfilCompletoPorId() throws Exception {
        when(usuarioService.buscarPerfilCompletoPorId(1L)).thenReturn(null);

        mockMvc.perform(get("/api/usuarios/{id}/perfil", 1L)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(usuarioService, times(1)).buscarPerfilCompletoPorId(1L);
    }

    @Test
    @DisplayName("GET /api/usuarios/{id}/perfil - Deve retornar 404 Not Found para ID inexistente")
    void deveRetornar404NoPerfilQuandoIdNaoExistir() throws Exception {
        when(usuarioService.buscarPerfilCompletoPorId(99L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado"));

        mockMvc.perform(get("/api/usuarios/{id}/perfil", 99L)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        verify(usuarioService, times(1)).buscarPerfilCompletoPorId(99L);
    }

    @Test
    @DisplayName("GET /api/usuarios/buscar - Deve retornar 200 OK ao buscar por e-mail válido")
    void deveBuscarUsuarioPorEmail() throws Exception {
        when(usuarioService.buscarResponsePorEmail("gianluca@email.com")).thenReturn(null);

        mockMvc.perform(get("/api/usuarios/buscar")
                        .param("email", "gianluca@email.com")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(usuarioService, times(1)).buscarResponsePorEmail("gianluca@email.com");
    }

    @Test
    @DisplayName("GET /api/usuarios/buscar - Deve retornar 400 Bad Request quando e-mail estiver em branco")
    void deveRetornar400QuandoEmailEmBranco() throws Exception {
        when(usuarioService.buscarResponsePorEmail("   "))
                .thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe um e-mail válido."));

        mockMvc.perform(get("/api/usuarios/buscar")
                        .param("email", "   ")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());

        verify(usuarioService, times(1)).buscarResponsePorEmail("   ");
    }

    @Test
    @DisplayName("GET /api/usuarios/buscar - Deve retornar 400 Bad Request sem parâmetro email")
    void deveRetornar400SemParametroEmail() throws Exception {
        mockMvc.perform(get("/api/usuarios/buscar")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(usuarioService);
    }

    @Test
    @DisplayName("GET /api/usuarios/{id}/historico - Deve retornar histórico com status e filtros opcionais")
    void deveListarHistoricoComFiltros() throws Exception {
        LocalDate inicio = LocalDate.of(2026, 11, 1);
        LocalDate fim = LocalDate.of(2026, 11, 28);
        ItemHistoricoDTO item = new ItemHistoricoDTO(
                "INFORMATICA",
                12.5,
                "CODEL Reciclagem",
                LocalDate.of(2026, 11, 20),
                StatusLote.EM_PROCESSAMENTO
        );

        when(usuarioService.listarHistorico(1L, CategoriaMaterial.INFORMATICA, inicio, fim))
                .thenReturn(List.of(item));

        mockMvc.perform(get("/api/usuarios/{id}/historico", 1L)
                        .param("categoriaMaterial", "INFORMATICA")
                        .param("dataInicio", "2026-11-01")
                        .param("dataFim", "2026-11-28")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].material").value("INFORMATICA"))
                .andExpect(jsonPath("$[0].pesoKg").value(12.5))
                .andExpect(jsonPath("$[0].status").value("EM_PROCESSAMENTO"));

        verify(usuarioService, times(1))
                .listarHistorico(1L, CategoriaMaterial.INFORMATICA, inicio, fim);
    }

    @Test
    @DisplayName("GET /api/usuarios/{id}/historico - Deve retornar 400 Bad Request para data ou categoria inválida")
    void deveRetornar400ParaFiltroInvalidoNoHistorico() throws Exception {
        mockMvc.perform(get("/api/usuarios/{id}/historico", 1L)
                        .param("dataInicio", "data-invalida"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        mockMvc.perform(get("/api/usuarios/{id}/historico", 1L)
                        .param("categoriaMaterial", "INEXISTENTE"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verify(usuarioService, never()).listarHistorico(any(), any(), any(), any());
    }

    @Test
    @DisplayName("GET /api/usuarios/{id}/perfil - Deve repassar filtros de categoria e período quando informados")
    void deveRepassarFiltrosNoPerfilCompleto() throws Exception {
        LocalDate inicio = LocalDate.of(2026, 11, 1);
        LocalDate fim = LocalDate.of(2026, 11, 28);
        when(usuarioService.buscarPerfilCompletoPorId(1L, CategoriaMaterial.PILHAS_BATERIAS, inicio, fim))
                .thenReturn(null);

        mockMvc.perform(get("/api/usuarios/{id}/perfil", 1L)
                        .param("categoriaMaterial", "PILHAS_BATERIAS")
                        .param("dataInicio", "2026-11-01")
                        .param("dataFim", "2026-11-28")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(usuarioService, times(1))
                .buscarPerfilCompletoPorId(1L, CategoriaMaterial.PILHAS_BATERIAS, inicio, fim);
    }

    @Test
    @DisplayName("GET /api/usuarios/{id}/historico - Deve consultar sem filtros e repassar 404/400 do serviço")
    void deveConsultarHistoricoSemFiltrosERepassarErros() throws Exception {
        ItemHistoricoDTO item = new ItemHistoricoDTO(
                "CABOS_CARREGADORES",
                2.0,
                "EcoPonto",
                LocalDate.of(2026, 11, 22),
                StatusLote.DESTINADO
        );

        when(usuarioService.listarHistorico(1L, null, null, null))
                .thenReturn(List.of(item));

        mockMvc.perform(get("/api/usuarios/{id}/historico", 1L)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("DESTINADO"));

        when(usuarioService.listarHistorico(99L, null, null, null))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado"));

        mockMvc.perform(get("/api/usuarios/{id}/historico", 99L)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        LocalDate inicio = LocalDate.of(2026, 11, 28);
        LocalDate fim = LocalDate.of(2026, 11, 1);
        when(usuarioService.listarHistorico(1L, null, inicio, fim))
                .thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Período inválido"));

        mockMvc.perform(get("/api/usuarios/{id}/historico", 1L)
                        .param("dataInicio", "2026-11-28")
                        .param("dataFim", "2026-11-01")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Período inválido"));
    }
}