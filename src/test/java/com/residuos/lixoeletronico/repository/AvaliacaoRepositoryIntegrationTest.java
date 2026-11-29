package com.residuos.lixoeletronico.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.residuos.lixoeletronico.dto.avaliacao.AvaliacaoCreateRequest;
import com.residuos.lixoeletronico.dto.avaliacao.AvaliacaoResponse;
import com.residuos.lixoeletronico.dto.avaliacao.CentroAvaliavelResponse;
import com.residuos.lixoeletronico.dto.avaliacao.ResumoAvaliacaoResponse;
import com.residuos.lixoeletronico.dto.lote.LoteResiduoCreateRequest;
import com.residuos.lixoeletronico.model.Empresa;
import com.residuos.lixoeletronico.model.Usuario;
import com.residuos.lixoeletronico.model.enums.CategoriaMaterial;
import com.residuos.lixoeletronico.model.enums.UrgenciaDescarte;
import com.residuos.lixoeletronico.service.AvaliacaoService;
import com.residuos.lixoeletronico.service.LoteResiduoService;

@SpringBootTest
@Transactional
class AvaliacaoRepositoryIntegrationTest {

    @Autowired
    private AvaliacaoService avaliacaoService;

    @Autowired
    private LoteResiduoService loteResiduoService;

    @Autowired
    private AvaliacaoRepository avaliacaoRepository;

    @Autowired
    private EmpresaRepository empresaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Test
    @DisplayName(
        "Deve permitir avaliação apenas em centros que recepcionaram o usuário, impedir duplicidade e calcular média"
    )
    void deveAplicarRegraDeNegocioDeAvaliacaoECalcularMedia() {
        Empresa centroRecepcionador = empresaRepository.save(
            new Empresa(
                null,
                "EcoCentro Visitado",
                "senha123",
                "visitado@ecocentro.com"
            )
        );
        Empresa centroNaoVisitado = empresaRepository.save(
            new Empresa(
                null,
                "EcoCentro Nao Visitado",
                "senha123",
                "naovisitado@ecocentro.com"
            )
        );

        Usuario joao = salvarUsuario("João Silva", "joao.aval@email.com");
        Usuario maria = salvarUsuario("Maria Souza", "maria.aval@email.com");

        loteResiduoService.registrarRecepcao(
            centroRecepcionador.getId(),
            new LoteResiduoCreateRequest(
                joao.getNome(),
                "(34) 99999-1111",
                LocalDate.now(),
                CategoriaMaterial.INFORMATICA,
                "Notebooks",
                new BigDecimal("10.000"),
                UrgenciaDescarte.MEDIA,
                joao.getId()
            )
        );
        loteResiduoService.registrarRecepcao(
            centroRecepcionador.getId(),
            new LoteResiduoCreateRequest(
                maria.getNome(),
                "(34) 99999-2222",
                LocalDate.now(),
                CategoriaMaterial.PILHAS_BATERIAS,
                "Pilhas",
                new BigDecimal("3.500"),
                UrgenciaDescarte.ALTA,
                maria.getId()
            )
        );

        List<CentroAvaliavelResponse> antesDeAvaliar =
            avaliacaoService.listarCentrosAvaliaveisPorUsuario(joao.getId());
        assertEquals(1, antesDeAvaliar.size());
        assertEquals(
            centroRecepcionador.getId(),
            antesDeAvaliar.get(0).empresaId()
        );
        assertFalse(antesDeAvaliar.get(0).jaAvaliado());

        ResponseStatusException forbiddenEx = assertThrows(
            ResponseStatusException.class,
            () ->
                avaliacaoService.registrarAvaliacao(
                    centroNaoVisitado.getId(),
                    new AvaliacaoCreateRequest(joao.getId(), 5, "Nunca fui lá")
                )
        );
        assertEquals(HttpStatus.FORBIDDEN, forbiddenEx.getStatusCode());

        AvaliacaoResponse avJoao = avaliacaoService.registrarAvaliacao(
            centroRecepcionador.getId(),
            new AvaliacaoCreateRequest(
                joao.getId(),
                5,
                "Excelente organização!"
            )
        );
        AvaliacaoResponse avMaria = avaliacaoService.registrarAvaliacao(
            centroRecepcionador.getId(),
            new AvaliacaoCreateRequest(maria.getId(), 4, "Bom atendimento.")
        );

        assertNotNull(avJoao.id());
        assertNotNull(avMaria.id());
        assertEquals(joao.getId(), avJoao.usuarioId());

        ResponseStatusException conflictEx = assertThrows(
            ResponseStatusException.class,
            () ->
                avaliacaoService.registrarAvaliacao(
                    centroRecepcionador.getId(),
                    new AvaliacaoCreateRequest(
                        joao.getId(),
                        3,
                        "Tentando avaliar de novo"
                    )
                )
        );
        assertEquals(HttpStatus.CONFLICT, conflictEx.getStatusCode());

        assertEquals(
            2L,
            avaliacaoRepository.countByEmpresaId(centroRecepcionador.getId())
        );
        ResumoAvaliacaoResponse resumo = avaliacaoService.obterResumoAvaliacoes(
            centroRecepcionador.getId()
        );
        assertEquals(2L, resumo.totalAvaliacoes());
        assertEquals(4.5, resumo.mediaNota());

        List<CentroAvaliavelResponse> depoisDeAvaliar =
            avaliacaoService.listarCentrosAvaliaveisPorUsuario(joao.getId());
        assertTrue(depoisDeAvaliar.get(0).jaAvaliado());
        assertEquals(5, depoisDeAvaliar.get(0).notaUsuario());
    }

    private Usuario salvarUsuario(String nome, String email) {
        Usuario usuario = new Usuario();
        usuario.setNome(nome);
        usuario.setEmail(email);
        usuario.setSenha("senha123");
        return usuarioRepository.save(usuario);
    }
}