package com.residuos.lixoeletronico.repository;

import static org.junit.jupiter.api.Assertions.*;

import com.residuos.lixoeletronico.dto.avaliacao.AvaliacaoCreateRequest;
import com.residuos.lixoeletronico.dto.avaliacao.AvaliacaoResponse;
import com.residuos.lixoeletronico.dto.avaliacao.CentroAvaliavelResponse;
import com.residuos.lixoeletronico.dto.avaliacao.ResumoAvaliacaoResponse;
import com.residuos.lixoeletronico.dto.lote.LoteResiduoCreateRequest;
import com.residuos.lixoeletronico.model.Empresa;
import com.residuos.lixoeletronico.model.Usuario;
<<<<<<< Updated upstream
=======
import com.residuos.lixoeletronico.model.enums.CategoriaMaterial;
import com.residuos.lixoeletronico.model.enums.UrgenciaDescarte;
>>>>>>> Stashed changes
import com.residuos.lixoeletronico.service.AvaliacaoService;
import com.residuos.lixoeletronico.service.LoteResiduoService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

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
<<<<<<< Updated upstream
        Long empresaId = empresa.getId();

        Usuario joao = salvarUsuario("João Silva", "joao@exemplo.com");
        Usuario maria = salvarUsuario("Maria Souza", "maria@exemplo.com");
        Usuario pedro = salvarUsuario("Pedro Santos", "pedro@exemplo.com");
        AvaliacaoResponse r1 = avaliacaoService.registrarAvaliacao(
                empresaId,
                new AvaliacaoCreateRequest(joao.getId(), 5, "Excelente organização!")
        );
        AvaliacaoResponse r2 = avaliacaoService.registrarAvaliacao(
                empresaId,
                new AvaliacaoCreateRequest(maria.getId(), 4, "Bom atendimento.")
        );
        AvaliacaoResponse r3 = avaliacaoService.registrarAvaliacao(
                empresaId,
                new AvaliacaoCreateRequest(pedro.getId(), 5, "Muito confiável.")
=======
        Empresa centroNaoVisitado = empresaRepository.save(
            new Empresa(
                null,
                "EcoCentro Nao Visitado",
                "senha123",
                "naovisitado@ecocentro.com"
            )
>>>>>>> Stashed changes
        );

        Usuario joao = criarUsuario("João Silva", "joao.aval@email.com");
        Usuario maria = criarUsuario("Maria Souza", "maria.aval@email.com");

        // Apenas centroRecepcionador recebe lotes de João e Maria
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

<<<<<<< Updated upstream
        AvaliacaoResponse atualizada = avaliacaoService.registrarAvaliacao(
                empresaId,
                new AvaliacaoCreateRequest(joao.getId(), 2, "Atualizada")
        );
        assertEquals(r1.id(), atualizada.id());
        assertEquals(2, atualizada.nota());
        assertEquals(3L, avaliacaoRepository.countByEmpresaId(empresaId));

        ResumoAvaliacaoResponse resumo = avaliacaoService.obterResumoAvaliacoes(empresaId);
        assertEquals(3L, resumo.totalAvaliacoes());
        assertEquals(3.7, resumo.mediaNota());
        assertEquals(3, resumo.avaliacoes().size());
        assertEquals("Pedro Santos", resumo.avaliacoes().get(0).nomeUsuario());
=======
        // 1. Centros avaliáveis de João deve conter apenas centroRecepcionador (ainda não avaliado)
        List<CentroAvaliavelResponse> antesDeAvaliar =
            avaliacaoService.listarCentrosAvaliaveisPorUsuario(joao.getId());
        assertEquals(1, antesDeAvaliar.size());
        assertEquals(
            centroRecepcionador.getId(),
            antesDeAvaliar.get(0).empresaId()
        );
        assertFalse(antesDeAvaliar.get(0).jaAvaliado());

        // 2. João tenta avaliar centro que nunca o recepcionou -> 403 Forbidden
        ResponseStatusException forbiddenEx = assertThrows(
            ResponseStatusException.class,
            () ->
                avaliacaoService.registrarAvaliacao(
                    centroNaoVisitado.getId(),
                    new AvaliacaoCreateRequest(joao.getId(), 5, "Nunca fui lá")
                )
        );
        assertEquals(HttpStatus.FORBIDDEN, forbiddenEx.getStatusCode());

        // 3. João e Maria avaliam centroRecepcionador -> sucesso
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

        // 4. João tenta avaliar novamente o mesmo centro -> 409 Conflict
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

        // 5. Verifica resumo, média e status nos centros avaliáveis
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

    private Usuario criarUsuario(String nome, String email) {
        Usuario u = new Usuario();
        u.setNome(nome);
        u.setEmail(email);
        u.setSenha("senha123");
        return usuarioRepository.save(u);
>>>>>>> Stashed changes
    }

    private Usuario salvarUsuario(String nome, String email) {
        Usuario usuario = new Usuario();
        usuario.setNome(nome);
        usuario.setEmail(email);
        usuario.setSenha("senha123");
        return usuarioRepository.save(usuario);
    }
}
