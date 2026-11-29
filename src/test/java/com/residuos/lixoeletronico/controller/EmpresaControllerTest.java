package com.residuos.lixoeletronico.controller;

import java.lang.reflect.Constructor;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.residuos.lixoeletronico.dto.empresa.BuscaEmpresasResponse;
import com.residuos.lixoeletronico.dto.empresa.EmpresaCreateRequest;
import com.residuos.lixoeletronico.dto.empresa.EmpresaProximaResponse;
import com.residuos.lixoeletronico.dto.empresa.EmpresaResponse;
import com.residuos.lixoeletronico.model.Empresa;
import com.residuos.lixoeletronico.service.EmpresaService;

@ExtendWith(MockitoExtension.class)
class EmpresaControllerTest {

    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private EmpresaService empresaService;

    @InjectMocks
    private EmpresaController empresaController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(empresaController).build();
    }

    @Test
    @DisplayName("POST /api/empresas deve cadastrar empresa e retornar 201 Created")
    void deveCadastrarEmpresaComSucesso() throws Exception {
        EmpresaCreateRequest request = criarRequestCadastro("Tech Recicla", "12345678000195", "tech@recicla.com", "senhaForte123");
        EmpresaResponse response = new EmpresaResponse(
                1L, "Tech Recicla", "tech@recicla.com",
                null, null, null, null, null,
                List.of(), Set.of(), BigDecimal.ZERO, Instant.now(), null
        );

        when(empresaService.criarEmpresa(any(EmpresaCreateRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/empresas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.nome").value("Tech Recicla"))
                .andExpect(jsonPath("$.email").value("tech@recicla.com"));
    }

    @Test
    @DisplayName("GET /api/empresas/{id}/perfil deve retornar 200 OK com dados da empresa")
    void deveRetornarPerfilComSucesso() throws Exception {
        EmpresaResponse response = new EmpresaResponse(
                1L, "CODEL Reciclagem", "contato@codel.com",
                null, null, "Quem somos nós", "Por que reciclamos", null,
                List.of(), Set.of(), new BigDecimal("67000.000"), Instant.now(), null
        );

        when(empresaService.buscarPerfilPorId(1L)).thenReturn(response);

        mockMvc.perform(get("/api/empresas/1/perfil"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.nome").value("CODEL Reciclagem"))
                .andExpect(jsonPath("$.quemSomos").value("Quem somos nós"));
    }

    @Test
    @DisplayName("GET /api/empresas/{id}/perfil com ID inexistente deve retornar 404 Not Found")
    void deveRetornarNotFoundQuandoPerfilNaoExistir() throws Exception {
        when(empresaService.buscarPerfilPorId(999L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Empresa não encontrada"));

        mockMvc.perform(get("/api/empresas/999/perfil"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /api/empresas/proximas deve retornar empresas ordenadas por proximidade")
    void deveRetornarEmpresasProximas() throws Exception {
        EmpresaProximaResponse item = new EmpresaProximaResponse(
                1L, "CODEL Reciclagem", "contato@codel.com", "12345678000195",
                "Av. João Naves de Ávila, 2200 - Santa Maria - Uberlândia - MG | CEP: 38408-100",
                "Av. João Naves de Ávila", "2200", "Santa Maria", "Uberlândia", "MG", "38408-100",
                "Separe os materiais", "Especializada em eletrônicos", "3432390000", "34996723880",
                List.of("INFORMATICA"), new BigDecimal("67000.0"), 1.5, "Mesmo bairro", true
        );

        when(empresaService.filtrarEOrdenarEmpresas(10L, "CODEL", "Uberlândia"))
                .thenReturn(List.of(item));

        mockMvc.perform(get("/api/empresas/proximas")
                        .param("usuarioId", "10")
                        .param("nome", "CODEL")
                        .param("endereco", "Uberlândia"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("CODEL Reciclagem"))
                .andExpect(jsonPath("$[0].etiquetaProximidade").value("Mesmo bairro"))
                .andExpect(jsonPath("$[0].localizacaoDisponivel").value(true));
    }

    @Test
    @DisplayName("GET /api/empresas/busca deve retornar diagnóstico de localização e estado vazio")
    void deveRetornarBuscaComDiagnosticoDeLocalizacao() throws Exception {
        BuscaEmpresasResponse diagnostico = new BuscaEmpresasResponse(
                List.of(),
                false,
                "Seu endereço não está cadastrado — exibindo pontos em ordem alfabética.",
                0L
        );

        when(empresaService.buscarEmpresasComStatus(7L, null, null)).thenReturn(diagnostico);

        mockMvc.perform(get("/api/empresas/busca").param("usuarioId", "7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.localizacaoUsuarioDisponivel").value(false))
                .andExpect(jsonPath("$.totalCadastradas").value(0))
                .andExpect(jsonPath("$.avisoLocalizacao").exists());
    }

    @Test
    @DisplayName("GET /api/empresas/{id} deve retornar 200 OK para empresa existente e 404 para inexistente")
    void deveBuscarEntidadePorId() throws Exception {
        Empresa empresa = new Empresa(1L, "CODEL Reciclagem", "codel123", "contato@codel.com");

        when(empresaService.buscarEntidadePorId(1L)).thenReturn(empresa);
        when(empresaService.buscarEntidadePorId(999L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Empresa não encontrada"));

        mockMvc.perform(get("/api/empresas/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("CODEL Reciclagem"));

        mockMvc.perform(get("/api/empresas/999"))
                .andExpect(status().isNotFound());
    }

    private EmpresaCreateRequest criarRequestCadastro(String nome, String cnpj, String email, String senha) {
        for (Constructor<?> ctor : EmpresaCreateRequest.class.getConstructors()) {
            Class<?>[] params = ctor.getParameterTypes();
            try {
                if (params.length == 6 && params[1] == String.class) {
                    return (EmpresaCreateRequest) ctor.newInstance(nome, cnpj, email, senha, null, null);
                }
                if (params.length == 5) {
                    return (EmpresaCreateRequest) ctor.newInstance(nome, email, senha, null, null);
                }
                Object[] args = new Object[params.length];
                if (params.length >= 1) args[0] = nome;
                if (params.length >= 2) args[1] = email;
                if (params.length >= 3) args[2] = senha;
                return (EmpresaCreateRequest) ctor.newInstance(args);
            } catch (Exception ignored) {
            }
        }
        throw new IllegalStateException("Construtor de EmpresaCreateRequest não encontrado");
    }
}