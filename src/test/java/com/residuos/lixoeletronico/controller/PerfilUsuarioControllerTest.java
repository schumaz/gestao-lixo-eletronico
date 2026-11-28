package com.residuos.lixoeletronico.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.residuos.lixoeletronico.config.UserSession;
import com.residuos.lixoeletronico.dto.usuario.ItemHistoricoDTO;
import com.residuos.lixoeletronico.model.Usuario;
import com.residuos.lixoeletronico.model.enums.CategoriaMaterial;
import com.residuos.lixoeletronico.model.enums.StatusLote;
import com.residuos.lixoeletronico.service.LoteResiduoService;
import com.residuos.lixoeletronico.service.UsuarioService;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationContext;

class PerfilUsuarioControllerTest {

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
        "Deve renderizar badges visuais de status distintos nos cards do histórico do usuário"
    )
    void deveExibirBadgeVisualDeStatusNosCardsDoHistorico() throws Exception {
        UsuarioService usuarioService = mock(UsuarioService.class);
        LoteResiduoService loteResiduoService = mock(LoteResiduoService.class);
        UserSession userSession = new UserSession();
        ApplicationContext appContext = mock(ApplicationContext.class);

        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNome("Lucas Mendes");
        usuario.setEmail("lucas@email.com");
        usuario.setTelefone("(34) 99999-8888");

        List<ItemHistoricoDTO> historico = List.of(
            new ItemHistoricoDTO(
                "INFORMATICA",
                5.0,
                "CODEL Reciclagem",
                LocalDate.now(),
                StatusLote.EM_ESTOQUE
            ),
            new ItemHistoricoDTO(
                "PILHAS_BATERIAS",
                1.5,
                "EcoPonto",
                LocalDate.now().minusDays(2),
                StatusLote.EM_PROCESSAMENTO
            ),
            new ItemHistoricoDTO(
                "CABOS_CARREGADORES",
                2.0,
                "CODEL Reciclagem",
                LocalDate.now().minusDays(5),
                StatusLote.DESTINADO
            ),
            new ItemHistoricoDTO(
                "OUTROS",
                0.5,
                "EcoPonto",
                LocalDate.now().minusDays(10),
                null
            )
        );

        when(usuarioService.buscarPorId(1L)).thenReturn(usuario);
        when(loteResiduoService.listarHistoricoPorUsuario(1L))
            .thenReturn(historico);
        when(loteResiduoService.calcularTotalKg(historico)).thenReturn(9.0);
        when(loteResiduoService.obterMaterialMaisDescartado(historico))
            .thenReturn("INFORMATICA");

        PerfilUsuarioController controller = new PerfilUsuarioController(
            usuarioService,
            loteResiduoService,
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

        executarNoJavaFx(() -> {
            controller.carregarPerfil(1L);

            Node content = ((ScrollPane) root).getContent();
            VBox containerHistorico = (VBox) content.lookup(
                "#containerHistorico"
            );
            assertNotNull(containerHistorico);
            assertEquals(4, containerHistorico.getChildren().size());

            List<Label> badges = containerHistorico
                .getChildren()
                .stream()
                .map(card -> (Label) card.lookup(".status-badge"))
                .toList();

            assertEquals(4, badges.size());
            badges.forEach(AssertionsHelper::assertNotNullBadge);

            assertEquals("Em Estoque", badges.get(0).getText());
            assertTrue(badges.get(0).getStyle().contains("#fef3c7"));
            assertTrue(badges.get(0).getStyleClass().contains("status-em-estoque"));

            assertEquals("Em Processamento", badges.get(1).getText());
            assertTrue(badges.get(1).getStyle().contains("#dbeafe"));
            assertTrue(
                badges.get(1).getStyleClass().contains("status-em-processamento")
            );

            assertEquals("Destinado", badges.get(2).getText());
            assertTrue(badges.get(2).getStyle().contains("#dcfce7"));
            assertTrue(badges.get(2).getStyleClass().contains("status-destinado"));

            assertEquals("Status não informado", badges.get(3).getText());
            assertTrue(badges.get(3).getStyle().contains("#f3f4f6"));
            assertTrue(badges.get(3).getStyleClass().contains("status-indefinido"));
            return null;
        });
    }

    @Test
    @DisplayName(
        "Deve mapear rótulo e estilo visual para todos os valores de StatusLote"
    )
    void deveFormatarStatusEEstiloParaTodosOsStatus() {
        assertEquals(
            "Em Estoque",
            PerfilUsuarioController.formatarStatus(StatusLote.EM_ESTOQUE)
        );
        assertEquals(
            "Em Processamento",
            PerfilUsuarioController.formatarStatus(StatusLote.EM_PROCESSAMENTO)
        );
        assertEquals(
            "Destinado",
            PerfilUsuarioController.formatarStatus(StatusLote.DESTINADO)
        );
        assertEquals(
            "Status não informado",
            PerfilUsuarioController.formatarStatus(null)
        );

        assertNotEquals(
            PerfilUsuarioController.obterEstiloBadgeStatus(StatusLote.EM_ESTOQUE),
            PerfilUsuarioController.obterEstiloBadgeStatus(
                StatusLote.EM_PROCESSAMENTO
            )
        );
        assertNotEquals(
            PerfilUsuarioController.obterEstiloBadgeStatus(
                StatusLote.EM_PROCESSAMENTO
            ),
            PerfilUsuarioController.obterEstiloBadgeStatus(StatusLote.DESTINADO)
        );
    }

    @Test
    @DisplayName(
        "Deve filtrar histórico por categoria e período, validar datas e limpar filtros preservando estatísticas"
    )
    @SuppressWarnings("unchecked")
    void deveFiltrarHistoricoPorCategoriaEPeriodoELimparFiltros()
        throws Exception {
        UsuarioService usuarioService = mock(UsuarioService.class);
        LoteResiduoService loteResiduoService = mock(LoteResiduoService.class);
        UserSession userSession = new UserSession();
        ApplicationContext appContext = mock(ApplicationContext.class);

        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNome("Lucas Mendes");
        usuario.setEmail("lucas@email.com");

        LocalDate inicio = LocalDate.now().minusDays(7);
        LocalDate fim = LocalDate.now();

        ItemHistoricoDTO item1 = new ItemHistoricoDTO(
            "INFORMATICA",
            5.0,
            "CODEL Reciclagem",
            fim,
            StatusLote.EM_ESTOQUE
        );
        ItemHistoricoDTO item2 = new ItemHistoricoDTO(
            "PILHAS_BATERIAS",
            2.0,
            "EcoPonto",
            inicio.minusDays(10),
            StatusLote.DESTINADO
        );
        List<ItemHistoricoDTO> completo = List.of(item1, item2);
        List<ItemHistoricoDTO> filtrado = List.of(item1);

        when(usuarioService.buscarPorId(1L)).thenReturn(usuario);
        when(loteResiduoService.listarHistoricoPorUsuario(1L)).thenReturn(
            completo
        );
        when(
            loteResiduoService.listarHistoricoPorUsuario(
                1L,
                CategoriaMaterial.INFORMATICA,
                inicio,
                fim
            )
        ).thenReturn(filtrado);
        when(
            loteResiduoService.listarHistoricoPorUsuario(
                1L,
                CategoriaMaterial.LAMPADAS,
                null,
                null
            )
        ).thenReturn(List.of());
        when(loteResiduoService.calcularTotalKg(completo)).thenReturn(7.0);
        when(loteResiduoService.obterMaterialMaisDescartado(completo))
            .thenReturn("INFORMATICA");

        PerfilUsuarioController controller = new PerfilUsuarioController(
            usuarioService,
            loteResiduoService,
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

        executarNoJavaFx(() -> {
            controller.carregarPerfil(1L);

            Node content = ((ScrollPane) root).getContent();
            ComboBox<CategoriaMaterial> cbFiltroCategoria =
                (ComboBox<CategoriaMaterial>) content.lookup(
                    "#cbFiltroCategoria"
                );
            DatePicker dpDataInicio = (DatePicker) content.lookup(
                "#dpDataInicio"
            );
            DatePicker dpDataFim = (DatePicker) content.lookup("#dpDataFim");
            Label lblMensagemFiltro = (Label) content.lookup(
                "#lblMensagemFiltro"
            );
            Label lblTotalKg = (Label) content.lookup("#lblTotalKg");
            VBox containerHistorico = (VBox) content.lookup(
                "#containerHistorico"
            );

            assertEquals(
                CategoriaMaterial.values().length + 1,
                cbFiltroCategoria.getItems().size()
            );
            assertNull(cbFiltroCategoria.getValue());
            assertEquals(2, containerHistorico.getChildren().size());
            assertEquals("7.0 kg", lblTotalKg.getText());

            // 1. Período inválido (dataInicio > dataFim) exibe erro sem chamar service
            dpDataInicio.setValue(fim);
            dpDataFim.setValue(inicio);
            controller.handleFiltrarHistorico();

            assertTrue(lblMensagemFiltro.isVisible());
            assertEquals(
                "A data inicial não pode ser posterior à data final.",
                lblMensagemFiltro.getText()
            );

            // 2. Filtro válido por categoria e período
            cbFiltroCategoria.setValue(CategoriaMaterial.INFORMATICA);
            dpDataInicio.setValue(inicio);
            dpDataFim.setValue(fim);
            controller.handleFiltrarHistorico();

            assertFalse(lblMensagemFiltro.isVisible());
            assertEquals(1, containerHistorico.getChildren().size());
            assertEquals("7.0 kg", lblTotalKg.getText());

            // 3. Filtro sem resultados exibe mensagem de estado vazio filtrado
            cbFiltroCategoria.setValue(CategoriaMaterial.LAMPADAS);
            dpDataInicio.setValue(null);
            dpDataFim.setValue(null);
            controller.handleFiltrarHistorico();

            assertEquals(1, containerHistorico.getChildren().size());
            Label lblVazio = (Label) containerHistorico.getChildren().get(0);
            assertEquals(
                "Nenhum descarte encontrado para os filtros selecionados.",
                lblVazio.getText()
            );

            // 4. Limpar filtros restaura lista completa
            controller.handleLimparFiltros();
            assertNull(cbFiltroCategoria.getValue());
            assertNull(dpDataInicio.getValue());
            assertNull(dpDataFim.getValue());
            assertEquals(2, containerHistorico.getChildren().size());
            return null;
        });

        verify(loteResiduoService, times(1)).listarHistoricoPorUsuario(
            1L,
            CategoriaMaterial.INFORMATICA,
            inicio,
            fim
        );
        verify(loteResiduoService, times(2)).listarHistoricoPorUsuario(1L);
    }

    @Test
    @DisplayName(
        "Deve filtrar histórico com data única, preservar badge de status nos cards filtrados e resolver usuário pela sessão"
    )
    @SuppressWarnings("unchecked")
    void deveFiltrarComDataUnicaResolverSessaoEExibirErroDoService()
        throws Exception {
        UsuarioService usuarioService = mock(UsuarioService.class);
        LoteResiduoService loteResiduoService = mock(LoteResiduoService.class);
        UserSession userSession = new UserSession();
        userSession.setUsuarioLogado(
            new com.residuos.lixoeletronico.dto.usuario.UsuarioResponse(
                7L,
                "Lucas Sessão",
                "lucas.sessao@email.com",
                null,
                null,
                null
            )
        );
        ApplicationContext appContext = mock(ApplicationContext.class);

        LocalDate inicio = LocalDate.now().minusDays(3);
        ItemHistoricoDTO itemProcessando = new ItemHistoricoDTO(
            "CELULARES_TABLETS",
            0.8,
            "EcoPonto",
            LocalDate.now(),
            StatusLote.EM_PROCESSAMENTO
        );

        when(
            loteResiduoService.listarHistoricoPorUsuario(
                7L,
                null,
                inicio,
                null
            )
        ).thenReturn(List.of(itemProcessando));

        when(
            loteResiduoService.listarHistoricoPorUsuario(
                7L,
                CategoriaMaterial.OUTROS,
                null,
                null
            )
        ).thenThrow(
            new org.springframework.web.server.ResponseStatusException(
                org.springframework.http.HttpStatus.BAD_REQUEST,
                "Erro simulado na consulta"
            )
        );

        PerfilUsuarioController controller = new PerfilUsuarioController(
            usuarioService,
            loteResiduoService,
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

        executarNoJavaFx(() -> {
            Node content = ((ScrollPane) root).getContent();
            ComboBox<CategoriaMaterial> cbFiltroCategoria =
                (ComboBox<CategoriaMaterial>) content.lookup(
                    "#cbFiltroCategoria"
                );
            DatePicker dpDataInicio = (DatePicker) content.lookup(
                "#dpDataInicio"
            );
            Label lblMensagemFiltro = (Label) content.lookup(
                "#lblMensagemFiltro"
            );
            VBox containerHistorico = (VBox) content.lookup(
                "#containerHistorico"
            );

            // Filtro apenas por data inicial usando usuário da UserSession
            dpDataInicio.setValue(inicio);
            controller.handleFiltrarHistorico();

            assertFalse(lblMensagemFiltro.isVisible());
            assertEquals(1, containerHistorico.getChildren().size());
            Label badge = (Label) containerHistorico
                .getChildren()
                .get(0)
                .lookup(".status-badge");
            assertNotNull(badge);
            assertEquals("Em Processamento", badge.getText());

            // Erro vindo do service deve aparecer na barra de filtro
            dpDataInicio.setValue(null);
            cbFiltroCategoria.setValue(CategoriaMaterial.OUTROS);
            controller.handleFiltrarHistorico();

            assertTrue(lblMensagemFiltro.isVisible());
            assertEquals(
                "Erro simulado na consulta",
                lblMensagemFiltro.getText()
            );
            return null;
        });

        verify(loteResiduoService, times(1)).listarHistoricoPorUsuario(
            7L,
            null,
            inicio,
            null
        );
    }

    private static final class AssertionsHelper {
        private static void assertNotNullBadge(Node badge) {
            assertNotNull(badge);
        }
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
