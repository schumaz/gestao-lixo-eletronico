package com.residuos.lixoeletronico.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import com.residuos.lixoeletronico.config.UserSession;
import com.residuos.lixoeletronico.dto.avaliacao.AvaliacaoCreateRequest;
import com.residuos.lixoeletronico.dto.avaliacao.AvaliacaoResponse;
import com.residuos.lixoeletronico.dto.avaliacao.CentroAvaliavelResponse;
import com.residuos.lixoeletronico.dto.avaliacao.ResumoAvaliacaoResponse;
import com.residuos.lixoeletronico.dto.usuario.UsuarioResponse;
import com.residuos.lixoeletronico.service.AvaliacaoService;
import com.residuos.lixoeletronico.service.LoteResiduoService;
import com.residuos.lixoeletronico.service.UsuarioService;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationContext;

class AvaliarCentroControllerTest {

    @BeforeAll
    static void inicializarJavaFx() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        try {
            Platform.startup(latch::countDown);
            assertTrue(
                latch.await(10, TimeUnit.SECONDS),
                "JavaFX Toolkit não iniciou no tempo esperado"
            );
        } catch (IllegalStateException ignored) {
            // Toolkit já inicializado
        }
        Platform.setImplicitExit(false);
    }

    @Test
    @DisplayName(
        "Deve carregar centros recepcionadores, selecionar estrelas, validar nota e enviar avaliação"
    )
    @SuppressWarnings("unchecked")
    void deveCarregarCentrosValidarEEnviarAvaliacao() throws Exception {
        AvaliacaoService avaliacaoService = mock(AvaliacaoService.class);
        ApplicationContext appContext = mock(ApplicationContext.class);

        UserSession userSession = new UserSession();
        userSession.setUsuarioLogado(
            new UsuarioResponse(
                7L,
                "João Silva",
                "joao@email.com",
                "(34) 99999-8888",
                null,
                null
            )
        );

        CentroAvaliavelResponse pendente = new CentroAvaliavelResponse(
            1L,
            "CODEL Reciclagem",
            2L,
            false,
            null
        );
        CentroAvaliavelResponse pendenteAtualizado =
            new CentroAvaliavelResponse(1L, "CODEL Reciclagem", 2L, true, 4);

        when(avaliacaoService.listarCentrosAvaliaveisPorUsuario(7L))
            .thenReturn(List.of(pendente))
            .thenReturn(List.of(pendenteAtualizado));

        when(avaliacaoService.obterResumoAvaliacoes(1L))
            .thenReturn(new ResumoAvaliacaoResponse(1L, 0.0, 0L, List.of()))
            .thenReturn(
                new ResumoAvaliacaoResponse(
                    1L,
                    4.0,
                    1L,
                    List.of(
                        new AvaliacaoResponse(
                            55L,
                            1L,
                            7L,
                            "João Silva",
                            4,
                            "Ótima triagem",
                            Instant.now()
                        )
                    )
                )
            );

        when(
            avaliacaoService.registrarAvaliacao(
                eq(1L),
                any(AvaliacaoCreateRequest.class)
            )
        ).thenReturn(
            new AvaliacaoResponse(
                55L,
                1L,
                7L,
                "João Silva",
                4,
                "Ótima triagem",
                Instant.now()
            )
        );

        AvaliarCentroController controller = new AvaliarCentroController(
            avaliacaoService,
            userSession,
            appContext
        );

        Parent root = executarNoJavaFx(() -> {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/AvaliarCentro.fxml")
            );
            loader.setControllerFactory(clazz -> controller);
            return loader.load();
        });

        executarNoJavaFx(() -> {
            ComboBox<CentroAvaliavelResponse> cbCentro =
                (ComboBox<CentroAvaliavelResponse>) root.lookup(
                    "#cbCentroColeta"
                );
            TableView<CentroAvaliavelResponse> tblCentros =
                (TableView<CentroAvaliavelResponse>) root.lookup(
                    "#tblCentrosVisitados"
                );
            Label lblMensagem = (Label) root.lookup("#lblMensagem");
            Label lblNota = (Label) root.lookup("#lblNotaSelecionada");
            Label lblMedia = (Label) root.lookup("#lblMediaCentro");
            Label lblTotal = (Label) root.lookup("#lblTotalAvaliacoesCentro");
            Button btnEstrela4 = (Button) root.lookup("#btnEstrela4");
            Button btnEstrela5 = (Button) root.lookup("#btnEstrela5");
            Button btnEnviar = (Button) root.lookup("#btnEnviarAvaliacao");
            TextArea txtComentario = (TextArea) root.lookup("#txtComentario");

            assertEquals(1, cbCentro.getItems().size());
            assertEquals(1, tblCentros.getItems().size());
            assertEquals("Sem nota", lblMedia.getText());
            assertFalse(btnEnviar.isDisabled());

            // 1. Tenta enviar sem nota selecionada
            controller.handleEnviarAvaliacao();
            assertEquals(
                "Selecione uma nota de 1 a 5 estrelas.",
                lblMensagem.getText()
            );
            verify(avaliacaoService, never()).registrarAvaliacao(any(), any());

            // 2. Seleciona 4 estrelas e preenche comentário
            controller.handleSelecionarEstrela4();
            assertEquals("★", btnEstrela4.getText());
            assertEquals("☆", btnEstrela5.getText());
            assertEquals("4 de 5 estrelas", lblNota.getText());

            txtComentario.setText("Ótima triagem");
            controller.handleEnviarAvaliacao();

            assertTrue(
                lblMensagem
                    .getText()
                    .contains("Avaliação #55 enviada com sucesso")
            );
            assertEquals("4.0 / 5.0", lblMedia.getText());
            assertEquals("(1 avaliação)", lblTotal.getText());
            assertTrue(btnEnviar.isDisabled());
            assertEquals("", txtComentario.getText());
            return null;
        });

        verify(avaliacaoService, times(1)).registrarAvaliacao(
            eq(1L),
            any(AvaliacaoCreateRequest.class)
        );
    }

    @Test
    @DisplayName(
        "Deve desabilitar envio e exibir aviso quando usuário não tiver centros que o recepcionaram"
    )
    void deveDesabilitarEnvioQuandoNaoHouverCentrosRecepcionados() throws Exception {
        AvaliacaoService avaliacaoService = mock(AvaliacaoService.class);
        ApplicationContext appContext = mock(ApplicationContext.class);

        UserSession userSession = new UserSession();
        userSession.setUsuarioLogado(
            new UsuarioResponse(
                8L,
                "Maria Souza",
                "maria@email.com",
                "(34) 98888-7777",
                null,
                null
            )
        );

        when(avaliacaoService.listarCentrosAvaliaveisPorUsuario(8L)).thenReturn(
            List.of()
        );

        AvaliarCentroController controller = new AvaliarCentroController(
            avaliacaoService,
            userSession,
            appContext
        );

        Parent root = executarNoJavaFx(() -> {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/AvaliarCentro.fxml")
            );
            loader.setControllerFactory(clazz -> controller);
            return loader.load();
        });

        executarNoJavaFx(() -> {
            Button btnEnviar = (Button) root.lookup("#btnEnviarAvaliacao");
            Label lblMensagem = (Label) root.lookup("#lblMensagem");
            assertTrue(btnEnviar.isDisabled());
            assertEquals(
                "Você ainda não possui descartes recepcionados por centros de coleta.",
                lblMensagem.getText()
            );
            return null;
        });
    }

    @Test
    @DisplayName(
        "Deve carregar PerfilUsuario.fxml com botão de acesso à tela de Avaliação"
    )
    void deveCarregarPerfilUsuarioComBotaoAvaliarCentro() throws Exception {
        UsuarioService usuarioService = mock(UsuarioService.class);
        LoteResiduoService loteService = mock(LoteResiduoService.class);
        ApplicationContext appContext = mock(ApplicationContext.class);
        UserSession userSession = new UserSession();

        PerfilUsuarioController controller = new PerfilUsuarioController(
            usuarioService,
            loteService,
            userSession,
            appContext
        );

        Parent root = executarNoJavaFx(() -> {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/PerfilUsuario.fxml")
            );
            loader.setControllerFactory(clazz -> controller);
            return loader.load();
        });

        assertInstanceOf(ScrollPane.class, root);
        assertNotNull(
            ((ScrollPane) root).getContent().lookup("#btnAvaliarCentro")
        );
    }

    @FunctionalInterface
    private interface JavaFxCallable<T> {
        T call() throws Exception;
    }

    private static <T> T executarNoJavaFx(
        JavaFxCallable<T> task
    ) throws Exception {
        CompletableFuture<T> future = new CompletableFuture<>();
        Platform.runLater(() -> {
            try {
                future.complete(task.call());
            } catch (Throwable t) {
                future.completeExceptionally(t);
            }
        });
        return future.get(10, TimeUnit.SECONDS);
    }
}
