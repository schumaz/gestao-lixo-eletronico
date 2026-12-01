package com.residuos.lixoeletronico.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationContext;

import com.residuos.lixoeletronico.config.UserSession;
import com.residuos.lixoeletronico.dto.empresa.BuscaEmpresasResponse;
import com.residuos.lixoeletronico.dto.empresa.EmpresaProximaResponse;
import com.residuos.lixoeletronico.dto.usuario.UsuarioResponse;
import com.residuos.lixoeletronico.service.EmpresaService;

import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

class PaginaInicialControllerTest {

    private EmpresaService empresaService;
    private PaginaInicialController controller;
    private Label lblIniciais;
    private Label lblNome;
    private Label lblInfoOrdenacao;
    private TextField txtFiltro;
    private HBox containerEmpresas;

    @BeforeAll
    static void iniciarJavaFx() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        try {
            Platform.startup(latch::countDown);
        } catch (IllegalStateException jaIniciado) {
            latch.countDown();
        }
        assertTrue(latch.await(5, TimeUnit.SECONDS));
    }

    @BeforeEach
    void setUp() throws Exception {
        empresaService = mock(EmpresaService.class);
        ApplicationContext ctx = mock(ApplicationContext.class);
        controller = new PaginaInicialController(empresaService, ctx);

        lblIniciais = new Label();
        lblNome = new Label();
        lblInfoOrdenacao = new Label();
        txtFiltro = new TextField();
        containerEmpresas = new HBox();

        injetar(controller, "lblIniciaisUsuario", lblIniciais);
        injetar(controller, "lblNomeUsuario", lblNome);
        injetar(controller, "lblInfoOrdenacao", lblInfoOrdenacao);
        injetar(controller, "txtFiltroEmpresa", txtFiltro);
        injetar(controller, "containerEmpresas", containerEmpresas);
    }

    @Test
    @DisplayName("Deve preencher cabeçalho do usuário e renderizar cartões de empresas")
    void deveRenderizarCartoesDeEmpresas() throws Exception {
        EmpresaProximaResponse emp = new EmpresaProximaResponse(
                1L, "CODEL Reciclagem", "codel@eco.com", "12345678000199",
                "Av. João Naves, 2200 - Uberlândia - MG",
                "Av. João Naves", "2200", "Santa Maria", "Uberlândia", "MG", "38408-100",
                "Instruções", "Sobre", "3432390000", "34996723880",
                List.of("INFORMATICA"), new BigDecimal("500.0"), 2.0, "Mesma cidade", true
        );

        when(empresaService.buscarEmpresasComStatus(eq(7L), eq(""), isNull()))
                .thenReturn(new BuscaEmpresasResponse(List.of(emp), true, null, 1L));

        executarNaFxThread(() -> controller.setUsuarioLogado(
                new UsuarioResponse(7L, "Gianluca", "gian@ufu.br", "34999998888", null, null)
        ));

        assertEquals("Gianluca", lblNome.getText());
        assertEquals("G", lblIniciais.getText());
        assertEquals(1, containerEmpresas.getChildren().size());
        assertTrue(containerEmpresas.getChildren().get(0) instanceof VBox);
    }

    @Test
    @DisplayName("Deve exibir painel de estado vazio quando não houver empresas cadastradas")
    void deveExibirEstadoVazioQuandoBancoSemEmpresas() throws Exception {
        when(empresaService.buscarEmpresasComStatus(any(), eq(""), isNull()))
                .thenReturn(new BuscaEmpresasResponse(List.of(), false, "Sem localização", 0L));

        executarNaFxThread(() -> controller.initialize());

        assertEquals(1, containerEmpresas.getChildren().size());
        VBox painelEstado = (VBox) containerEmpresas.getChildren().get(0);
        Label titulo = (Label) painelEstado.getChildren().get(0);
        assertEquals("Nenhum ponto de coleta cadastrado", titulo.getText());
    }

    @Test
    @DisplayName("Deve exibir aviso de erro de localização do usuário sem bloquear os cartões")
    void deveExibirAvisoQuandoUsuarioSemLocalizacao() throws Exception {
        EmpresaProximaResponse emp = new EmpresaProximaResponse(
                1L, "EcoPonto", "eco@eco.com", "12345678000199",
                "Endereço não cadastrado",
                "", "", "", "", "", "",
                "", "", "", "", List.of(), BigDecimal.ZERO, null, "Localização não informada", false
        );

        when(empresaService.buscarEmpresasComStatus(eq(7L), eq(""), isNull()))
                .thenReturn(new BuscaEmpresasResponse(
                        List.of(emp),
                        false,
                        "Seu endereço não está cadastrado — exibindo pontos em ordem alfabética.",
                        1L
                ));

        executarNaFxThread(() -> controller.setUsuarioLogado(
                new UsuarioResponse(7L, "Gianluca", "gian@ufu.br", "34999998888", null, null)
        ));

        assertTrue(lblInfoOrdenacao.getText().contains("Seu endereço não está cadastrado"));
        assertEquals(1, containerEmpresas.getChildren().size());
    }

    @Test
    @DisplayName("Deve carregar PaginaInicial.fxml com botão Sair e limpar UserSession no logout")
    void deveCarregarBotaoSairELimparSessaoNoLogout() throws Exception {
        UserSession userSession = new UserSession();
        userSession.setUsuarioLogado(
                new UsuarioResponse(7L, "Gianluca", "gian@ufu.br", "34999998888", null, null)
        );
        ApplicationContext ctx = mock(ApplicationContext.class);
        when(empresaService.buscarEmpresasComStatus(any(), eq(""), isNull()))
                .thenReturn(new BuscaEmpresasResponse(List.of(), false, null, 0L));

        PaginaInicialController fxmlController = new PaginaInicialController(
                empresaService,
                ctx,
                userSession
        );

        CountDownLatch latch = new CountDownLatch(1);
        final Button[] btnSairRef = new Button[1];
        Platform.runLater(() -> {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/PaginaInicial.fxml"));
                loader.setControllerFactory(clazz -> fxmlController);
                Parent root = loader.load();
                btnSairRef[0] = (Button) root.lookup("#btnSair");
            } catch (Exception e) {
                throw new RuntimeException(e);
            } finally {
                latch.countDown();
            }
        });
        assertTrue(latch.await(5, TimeUnit.SECONDS));
        assertEquals("Sair", btnSairRef[0].getText());

        executarNaFxThread(() -> fxmlController.handleLogout(
                new javafx.event.ActionEvent(btnSairRef[0], btnSairRef[0])
        ));
        assertTrue(userSession.getUsuarioLogado() == null);
    }

    private void executarNaFxThread(Runnable acao) throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        Platform.runLater(() -> {
            try {
                acao.run();
            } finally {
                latch.countDown();
            }
        });
        assertTrue(latch.await(5, TimeUnit.SECONDS));
    }

    private void injetar(Object alvo, String campo, Object valor) throws Exception {
        Field f = alvo.getClass().getDeclaredField(campo);
        f.setAccessible(true);
        f.set(alvo, valor);
    }
}