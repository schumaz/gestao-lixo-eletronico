package com.residuos.lixoeletronico.repository;

import com.residuos.lixoeletronico.dto.avaliacao.AvaliacaoCreateRequest;
import com.residuos.lixoeletronico.dto.avaliacao.AvaliacaoResponse;
import com.residuos.lixoeletronico.dto.avaliacao.ResumoAvaliacaoResponse;
import com.residuos.lixoeletronico.model.Empresa;
import com.residuos.lixoeletronico.model.Usuario;
import com.residuos.lixoeletronico.service.AvaliacaoService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class AvaliacaoRepositoryIntegrationTest {

    @Autowired
    private AvaliacaoService avaliacaoService;

    @Autowired
    private AvaliacaoRepository avaliacaoRepository;

    @Autowired
    private EmpresaRepository empresaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Test
    @DisplayName("Deve persistir avaliações no banco e calcular média e contagem corretamente")
    void devePersistirAvaliacoesECalcularMedia() {
        Empresa empresa = empresaRepository.save(
                new Empresa(null, "EcoCentro Avaliado", "senha123", "avaliado@ecocentro.com")
        );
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
        );

        assertNotNull(r1.id());
        assertNotNull(r2.id());
        assertNotNull(r3.id());

        assertEquals(3L, avaliacaoRepository.countByEmpresaId(empresaId));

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
    }

    private Usuario salvarUsuario(String nome, String email) {
        Usuario usuario = new Usuario();
        usuario.setNome(nome);
        usuario.setEmail(email);
        usuario.setSenha("senha123");
        return usuarioRepository.save(usuario);
    }
}
