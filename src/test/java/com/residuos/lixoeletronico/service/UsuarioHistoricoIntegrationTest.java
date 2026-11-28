package com.residuos.lixoeletronico.service;

import static org.junit.jupiter.api.Assertions.*;

import com.residuos.lixoeletronico.dto.lote.LoteResiduoCreateRequest;
import com.residuos.lixoeletronico.dto.lote.LoteResiduoResponse;
import com.residuos.lixoeletronico.dto.usuario.ItemHistoricoDTO;
import com.residuos.lixoeletronico.dto.usuario.UsuarioPerfilResponse;
import com.residuos.lixoeletronico.model.Empresa;
import com.residuos.lixoeletronico.model.Usuario;
import com.residuos.lixoeletronico.model.enums.CategoriaMaterial;
import com.residuos.lixoeletronico.model.enums.StatusLote;
import com.residuos.lixoeletronico.model.enums.UrgenciaDescarte;
import com.residuos.lixoeletronico.repository.EmpresaRepository;
import com.residuos.lixoeletronico.repository.LoteResiduoRepository;
import com.residuos.lixoeletronico.repository.UsuarioRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class UsuarioHistoricoIntegrationTest {

    private static final ParameterizedTypeReference<List<ItemHistoricoDTO>>
        LISTA_HISTORICO_TYPE = new ParameterizedTypeReference<>() {};

    @LocalServerPort
    private int port;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private EmpresaRepository empresaRepository;

    @Autowired
    private LoteResiduoRepository loteResiduoRepository;

    @Autowired
    private LoteResiduoService loteResiduoService;

    private RestClient restClient;
    private Long empresaCriadaId;
    private Long usuarioCriadoId;

    @BeforeEach
    void setUp() {
        restClient = RestClient.builder()
            .baseUrl("http://localhost:" + port)
            .build();
    }

    @AfterEach
    void tearDown() {
        if (empresaCriadaId != null) {
            loteResiduoRepository.deleteAll(
                loteResiduoRepository
                    .findByEmpresaIdOrderByDataRecepcaoDescIdDesc(empresaCriadaId)
            );
            empresaRepository.deleteById(empresaCriadaId);
            empresaCriadaId = null;
        }
        if (usuarioCriadoId != null) {
            usuarioRepository.deleteById(usuarioCriadoId);
            usuarioCriadoId = null;
        }
    }

    @Test
    @DisplayName(
        "Deve retornar histórico do usuário com status de destinação e filtrar por categoria e período via API"
    )
    void deveConsultarHistoricoComStatusEFiltrosPorCategoriaEPeriodo() {
        Empresa empresa = empresaRepository.save(
            new Empresa(null, "Eco Transparência", "senha123", "transp@eco.com")
        );
        empresaCriadaId = empresa.getId();

        Usuario usuario = new Usuario();
        usuario.setNome("Lucas Mendes");
        usuario.setCpf("99988877766");
        usuario.setEmail("lucas.historico@email.com");
        usuario.setSenha("senha123");
        usuario = usuarioRepository.save(usuario);
        usuarioCriadoId = usuario.getId();

        LocalDate hoje = LocalDate.now();
        LocalDate cincoDiasAtras = hoje.minusDays(5);
        LocalDate vinteDiasAtras = hoje.minusDays(20);

        LoteResiduoResponse loteRecente = loteResiduoService.registrarRecepcao(
            empresaCriadaId,
            new LoteResiduoCreateRequest(
                usuario.getNome(),
                usuario.getEmail(),
                hoje,
                CategoriaMaterial.INFORMATICA,
                "Notebook Dell",
                new BigDecimal("4.500"),
                UrgenciaDescarte.MEDIA,
                usuarioCriadoId
            )
        );
        LoteResiduoResponse loteProcessando = loteResiduoService.registrarRecepcao(
            empresaCriadaId,
            new LoteResiduoCreateRequest(
                usuario.getNome(),
                usuario.getEmail(),
                cincoDiasAtras,
                CategoriaMaterial.PILHAS_BATERIAS,
                "Baterias AA",
                new BigDecimal("1.200"),
                UrgenciaDescarte.ALTA,
                usuarioCriadoId
            )
        );
        LoteResiduoResponse loteAntigo = loteResiduoService.registrarRecepcao(
            empresaCriadaId,
            new LoteResiduoCreateRequest(
                usuario.getNome(),
                usuario.getEmail(),
                vinteDiasAtras,
                CategoriaMaterial.INFORMATICA,
                "Teclado USB",
                new BigDecimal("0.800"),
                UrgenciaDescarte.BAIXA,
                usuarioCriadoId
            )
        );

        loteResiduoService.atualizarStatus(
            empresaCriadaId,
            loteProcessando.id(),
            StatusLote.EM_PROCESSAMENTO
        );
        loteResiduoService.atualizarStatus(
            empresaCriadaId,
            loteAntigo.id(),
            StatusLote.EM_PROCESSAMENTO
        );
        loteResiduoService.atualizarStatus(
            empresaCriadaId,
            loteAntigo.id(),
            StatusLote.DESTINADO
        );

        // 1. Histórico completo deve conter os 3 status distintos
        List<ItemHistoricoDTO> completo = restClient
            .get()
            .uri("/api/usuarios/{id}/historico", usuarioCriadoId)
            .retrieve()
            .body(LISTA_HISTORICO_TYPE);

        assertNotNull(completo);
        assertEquals(3, completo.size());
        assertEquals(StatusLote.EM_ESTOQUE, completo.get(0).status());
        assertEquals(StatusLote.EM_PROCESSAMENTO, completo.get(1).status());
        assertEquals(StatusLote.DESTINADO, completo.get(2).status());

        // 2. Filtro por categoria INFORMATICA retorna 2 itens
        List<ItemHistoricoDTO> apenasInformatica = restClient
            .get()
            .uri(
                "/api/usuarios/{id}/historico?categoriaMaterial=INFORMATICA",
                usuarioCriadoId
            )
            .retrieve()
            .body(LISTA_HISTORICO_TYPE);

        assertNotNull(apenasInformatica);
        assertEquals(2, apenasInformatica.size());
        assertEquals(loteRecente.dataRecepcao(), apenasInformatica.get(0).dataDescarte());
        assertEquals(StatusLote.DESTINADO, apenasInformatica.get(1).status());

        // 3. Filtro por categoria + período inclusivo retorna apenas o lote recente
        List<ItemHistoricoDTO> filtradoCategoriaEPeriodo = restClient
            .get()
            .uri(uriBuilder ->
                uriBuilder
                    .path("/api/usuarios/{id}/historico")
                    .queryParam("categoriaMaterial", "INFORMATICA")
                    .queryParam("dataInicio", cincoDiasAtras.toString())
                    .queryParam("dataFim", hoje.toString())
                    .build(usuarioCriadoId)
            )
            .retrieve()
            .body(LISTA_HISTORICO_TYPE);

        assertNotNull(filtradoCategoriaEPeriodo);
        assertEquals(1, filtradoCategoriaEPeriodo.size());
        assertEquals(StatusLote.EM_ESTOQUE, filtradoCategoriaEPeriodo.get(0).status());
        assertEquals(4.5, filtradoCategoriaEPeriodo.get(0).pesoKg());

        // 4. Perfil com filtro por período retorna histórico filtrado e status
        UsuarioPerfilResponse perfilFiltrado = restClient
            .get()
            .uri(uriBuilder ->
                uriBuilder
                    .path("/api/usuarios/{id}/perfil")
                    .queryParam("dataInicio", cincoDiasAtras.toString())
                    .queryParam("dataFim", cincoDiasAtras.toString())
                    .build(usuarioCriadoId)
            )
            .retrieve()
            .body(UsuarioPerfilResponse.class);

        assertNotNull(perfilFiltrado);
        assertEquals(1, perfilFiltrado.historico().size());
        assertEquals(
            StatusLote.EM_PROCESSAMENTO,
            perfilFiltrado.historico().get(0).status()
        );

        // 5. Período inválido (dataInicio > dataFim) deve retornar 400 Bad Request
        RestClientResponseException exPeriodo = assertThrows(
            RestClientResponseException.class,
            () ->
                restClient
                    .get()
                    .uri(uriBuilder ->
                        uriBuilder
                            .path("/api/usuarios/{id}/historico")
                            .queryParam("dataInicio", hoje.toString())
                            .queryParam("dataFim", cincoDiasAtras.toString())
                            .build(usuarioCriadoId)
                    )
                    .retrieve()
                    .body(LISTA_HISTORICO_TYPE)
        );
        assertEquals(400, exPeriodo.getStatusCode().value());

        // 6. Filtro apenas com dataInicio (sem dataFim) e apenas com dataFim (sem dataInicio)
        List<ItemHistoricoDTO> apenasDataInicio = restClient
            .get()
            .uri(uriBuilder ->
                uriBuilder
                    .path("/api/usuarios/{id}/historico")
                    .queryParam("dataInicio", cincoDiasAtras.toString())
                    .build(usuarioCriadoId)
            )
            .retrieve()
            .body(LISTA_HISTORICO_TYPE);
        assertNotNull(apenasDataInicio);
        assertEquals(2, apenasDataInicio.size());

        List<ItemHistoricoDTO> apenasDataFim = restClient
            .get()
            .uri(uriBuilder ->
                uriBuilder
                    .path("/api/usuarios/{id}/historico")
                    .queryParam("dataFim", vinteDiasAtras.toString())
                    .build(usuarioCriadoId)
            )
            .retrieve()
            .body(LISTA_HISTORICO_TYPE);
        assertNotNull(apenasDataFim);
        assertEquals(1, apenasDataFim.size());
        assertEquals(StatusLote.DESTINADO, apenasDataFim.get(0).status());

        // 7. Categoria sem registros retorna lista vazia
        List<ItemHistoricoDTO> semResultados = restClient
            .get()
            .uri(
                "/api/usuarios/{id}/historico?categoriaMaterial=LAMPADAS",
                usuarioCriadoId
            )
            .retrieve()
            .body(LISTA_HISTORICO_TYPE);
        assertNotNull(semResultados);
        assertTrue(semResultados.isEmpty());

        // 8. Usuário inexistente retorna 404 Not Found
        RestClientResponseException exUsuarioInexistente = assertThrows(
            RestClientResponseException.class,
            () ->
                restClient
                    .get()
                    .uri("/api/usuarios/{id}/historico", 999999L)
                    .retrieve()
                    .body(LISTA_HISTORICO_TYPE)
        );
        assertEquals(404, exUsuarioInexistente.getStatusCode().value());

        // 9. Isolamento entre usuários: lote de outro usuário não aparece no histórico de Lucas
        Usuario outroUsuario = new Usuario();
        outroUsuario.setNome("Outro Usuário");
        outroUsuario.setCpf("11122233344");
        outroUsuario.setEmail("outro.historico@email.com");
        outroUsuario.setSenha("senha123");
        outroUsuario = usuarioRepository.save(outroUsuario);

        try {
            loteResiduoService.registrarRecepcao(
                empresaCriadaId,
                new LoteResiduoCreateRequest(
                    outroUsuario.getNome(),
                    outroUsuario.getEmail(),
                    hoje,
                    CategoriaMaterial.INFORMATICA,
                    "Monitor",
                    new BigDecimal("3.000"),
                    UrgenciaDescarte.MEDIA,
                    outroUsuario.getId()
                )
            );

            List<ItemHistoricoDTO> historicoLucas = restClient
                .get()
                .uri("/api/usuarios/{id}/historico", usuarioCriadoId)
                .retrieve()
                .body(LISTA_HISTORICO_TYPE);
            assertNotNull(historicoLucas);
            assertEquals(3, historicoLucas.size());
        } finally {
            loteResiduoRepository.deleteAll(
                loteResiduoRepository
                    .findByEmpresaIdOrderByDataRecepcaoDescIdDesc(empresaCriadaId)
            );
            usuarioRepository.deleteById(outroUsuario.getId());
        }
    }
}
