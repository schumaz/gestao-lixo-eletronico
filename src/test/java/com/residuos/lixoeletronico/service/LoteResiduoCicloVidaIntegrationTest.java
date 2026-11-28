package com.residuos.lixoeletronico.service;

import static org.junit.jupiter.api.Assertions.*;

import com.residuos.lixoeletronico.dto.ApiErrorResponse;
import com.residuos.lixoeletronico.dto.lote.LoteResiduoCreateRequest;
import com.residuos.lixoeletronico.dto.lote.LoteResiduoResponse;
import com.residuos.lixoeletronico.dto.lote.LoteResiduoStatusUpdateRequest;
import com.residuos.lixoeletronico.model.Empresa;
import com.residuos.lixoeletronico.model.enums.CategoriaMaterial;
import com.residuos.lixoeletronico.model.enums.StatusLote;
import com.residuos.lixoeletronico.model.enums.UrgenciaDescarte;
import com.residuos.lixoeletronico.repository.EmpresaRepository;
import com.residuos.lixoeletronico.repository.LoteResiduoRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class LoteResiduoCicloVidaIntegrationTest {

    private static final ParameterizedTypeReference<List<LoteResiduoResponse>>
        LISTA_LOTES_TYPE = new ParameterizedTypeReference<>() {};

    @LocalServerPort
    private int port;

    @Autowired
    private EmpresaRepository empresaRepository;

    @Autowired
    private LoteResiduoRepository loteResiduoRepository;

    @Autowired
    private LoteResiduoService loteResiduoService;

    private RestClient restClient;
    private final List<Long> empresasCriadas = new ArrayList<>();

    @BeforeEach
    void setUp() {
        restClient = RestClient.builder()
            .baseUrl("http://localhost:" + port)
            .build();
    }

    @AfterEach
    void tearDown() {
        for (Long empresaId : empresasCriadas) {
            loteResiduoRepository.deleteAll(
                loteResiduoRepository
                    .findByEmpresaIdOrderByDataRecepcaoDescIdDesc(empresaId)
            );
            empresaRepository.deleteById(empresaId);
        }
        empresasCriadas.clear();
    }

    @Test
    @DisplayName(
        "Deve executar ciclo de vida completo via HTTP, rejeitar transições inválidas, isolar empresas e manter balanço de massa"
    )
    void deveExecutarCicloDeVidaCompletoEIsolarEmpresasViaHttp() {
        Empresa empresaA = empresaRepository.save(
            new Empresa(null, "Recicla Alfa", "senha123", "alfa.ciclo@eco.com")
        );
        Empresa empresaB = empresaRepository.save(
            new Empresa(null, "Recicla Beta", "senha123", "beta.ciclo@eco.com")
        );
        empresasCriadas.add(empresaA.getId());
        empresasCriadas.add(empresaB.getId());

        LoteResiduoResponse loteA1 = loteResiduoService.registrarRecepcao(
            empresaA.getId(),
            new LoteResiduoCreateRequest(
                "Mariana",
                "(34) 99111-1111",
                LocalDate.now(),
                CategoriaMaterial.INFORMATICA,
                "Notebooks",
                new BigDecimal("30.000"),
                UrgenciaDescarte.ALTA
            )
        );
        LoteResiduoResponse loteA2 = loteResiduoService.registrarRecepcao(
            empresaA.getId(),
            new LoteResiduoCreateRequest(
                "Carlos",
                "(34) 99222-2222",
                LocalDate.now().minusDays(1),
                CategoriaMaterial.PILHAS_BATERIAS,
                "Baterias",
                new BigDecimal("12.500"),
                UrgenciaDescarte.CRITICA
            )
        );
        LoteResiduoResponse loteB1 = loteResiduoService.registrarRecepcao(
            empresaB.getId(),
            new LoteResiduoCreateRequest(
                "Fernanda",
                "(34) 99333-3333",
                LocalDate.now(),
                CategoriaMaterial.CABOS_CARREGADORES,
                "Cabos USB",
                new BigDecimal("8.000"),
                UrgenciaDescarte.MEDIA
            )
        );

        // 1. Transição válida via PATCH /api/empresas/{empresaId}/lotes/{loteId}/status
        LoteResiduoResponse a1Processando = patchStatusEmpresa(
            empresaA.getId(),
            loteA1.id(),
            StatusLote.EM_PROCESSAMENTO
        );
        assertEquals(StatusLote.EM_PROCESSAMENTO, a1Processando.status());

        // 2. Retrocesso inválido (EM_PROCESSAMENTO -> EM_ESTOQUE) retorna 409 e não altera banco
        RestClientResponseException exRetrocesso = assertThrows(
            RestClientResponseException.class,
            () ->
                patchStatusEmpresa(
                    empresaA.getId(),
                    loteA1.id(),
                    StatusLote.EM_ESTOQUE
                )
        );
        assertEquals(409, exRetrocesso.getStatusCode().value());
        ApiErrorResponse erroRetrocesso = exRetrocesso.getResponseBodyAs(
            ApiErrorResponse.class
        );
        assertNotNull(erroRetrocesso);
        assertEquals(409, erroRetrocesso.status());

        // 3. Transição válida via PATCH /api/lotes/{loteId}/status (EM_PROCESSAMENTO -> DESTINADO)
        LoteResiduoResponse a1Destinado = restClient
            .patch()
            .uri("/api/lotes/{loteId}/status", loteA1.id())
            .contentType(MediaType.APPLICATION_JSON)
            .body(new LoteResiduoStatusUpdateRequest(StatusLote.DESTINADO))
            .retrieve()
            .body(LoteResiduoResponse.class);
        assertNotNull(a1Destinado);
        assertEquals(StatusLote.DESTINADO, a1Destinado.status());

        // 4. Transição a partir do estado terminal DESTINADO retorna 409
        RestClientResponseException exTerminal = assertThrows(
            RestClientResponseException.class,
            () ->
                patchStatusEmpresa(
                    empresaA.getId(),
                    loteA1.id(),
                    StatusLote.EM_PROCESSAMENTO
                )
        );
        assertEquals(409, exTerminal.getStatusCode().value());

        // 5. Isolamento entre empresas: Empresa A não pode alterar lote da Empresa B (404)
        RestClientResponseException exOutraEmpresa = assertThrows(
            RestClientResponseException.class,
            () ->
                patchStatusEmpresa(
                    empresaA.getId(),
                    loteB1.id(),
                    StatusLote.EM_PROCESSAMENTO
                )
        );
        assertEquals(404, exOutraEmpresa.getStatusCode().value());
        assertEquals(
            StatusLote.EM_ESTOQUE,
            loteResiduoRepository.findById(loteB1.id()).orElseThrow().getStatus()
        );

        // 6. Avança loteA2 para EM_PROCESSAMENTO e verifica consultas GET com filtro por status
        patchStatusEmpresa(
            empresaA.getId(),
            loteA2.id(),
            StatusLote.EM_PROCESSAMENTO
        );

        List<LoteResiduoResponse> estoqueEmpresaA = restClient
            .get()
            .uri("/api/empresas/{empresaId}/lotes?status=EM_ESTOQUE", empresaA.getId())
            .retrieve()
            .body(LISTA_LOTES_TYPE);
        assertNotNull(estoqueEmpresaA);
        assertTrue(estoqueEmpresaA.isEmpty());

        List<LoteResiduoResponse> processandoEmpresaA = restClient
            .get()
            .uri(
                "/api/empresas/{empresaId}/lotes?status=EM_PROCESSAMENTO",
                empresaA.getId()
            )
            .retrieve()
            .body(LISTA_LOTES_TYPE);
        assertNotNull(processandoEmpresaA);
        assertEquals(1, processandoEmpresaA.size());
        assertEquals(loteA2.id(), processandoEmpresaA.get(0).id());

        // Consulta global em /api/lotes?status=EM_ESTOQUE deve conter apenas loteB1 entre as empresas de teste
        List<LoteResiduoResponse> estoqueGlobal = restClient
            .get()
            .uri("/api/lotes?status=EM_ESTOQUE")
            .retrieve()
            .body(LISTA_LOTES_TYPE);
        assertNotNull(estoqueGlobal);
        assertTrue(estoqueGlobal.stream().anyMatch(l -> l.id().equals(loteB1.id())));
        assertFalse(estoqueGlobal.stream().anyMatch(l -> l.id().equals(loteA1.id())));
        assertFalse(estoqueGlobal.stream().anyMatch(l -> l.id().equals(loteA2.id())));

        // 7. Balanço de massa preciso por estágio do ciclo de vida
        assertEquals(
            0,
            BigDecimal.ZERO.compareTo(
                loteResiduoRepository.somarPesoKgPorEmpresaEStatus(
                    empresaA.getId(),
                    StatusLote.EM_ESTOQUE
                )
            )
        );
        assertEquals(
            0,
            new BigDecimal("12.500").compareTo(
                loteResiduoRepository.somarPesoKgPorEmpresaEStatus(
                    empresaA.getId(),
                    StatusLote.EM_PROCESSAMENTO
                )
            )
        );
        assertEquals(
            0,
            new BigDecimal("30.000").compareTo(
                loteResiduoRepository.somarPesoKgPorEmpresaEStatus(
                    empresaA.getId(),
                    StatusLote.DESTINADO
                )
            )
        );
        Empresa empresaAAtualizada = empresaRepository
            .findById(empresaA.getId())
            .orElseThrow();
        assertEquals(
            0,
            new BigDecimal("42.500").compareTo(
                empresaAAtualizada.getTotalKgDescartado()
            )
        );
    }

    private LoteResiduoResponse patchStatusEmpresa(
        Long empresaId,
        Long loteId,
        StatusLote novoStatus
    ) {
        return restClient
            .patch()
            .uri(
                "/api/empresas/{empresaId}/lotes/{loteId}/status",
                empresaId,
                loteId
            )
            .contentType(MediaType.APPLICATION_JSON)
            .body(new LoteResiduoStatusUpdateRequest(novoStatus))
            .retrieve()
            .body(LoteResiduoResponse.class);
    }
}
