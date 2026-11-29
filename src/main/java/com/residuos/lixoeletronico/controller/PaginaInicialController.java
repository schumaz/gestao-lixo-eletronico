package com.residuos.lixoeletronico.controller;

import java.io.IOException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.residuos.lixoeletronico.dto.empresa.EmpresaProximaResponse;
import com.residuos.lixoeletronico.dto.usuario.UsuarioResponse;
import com.residuos.lixoeletronico.model.Empresa;
import com.residuos.lixoeletronico.service.EmpresaService;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

@Component
public class PaginaInicialController {

    @FXML
    private Label lblIniciaisUsuario;

    @FXML
    private Label lblNomeUsuario;

    @FXML
    private TextField txtFiltroEmpresa;

    @FXML
    private Label lblInfoOrdenacao;

    @FXML
    private HBox containerEmpresas;

    private final EmpresaService empresaService;
    private final ApplicationContext springContext;

    private UsuarioResponse usuarioLogado;

    @Autowired
    public PaginaInicialController(EmpresaService empresaService, ApplicationContext springContext) {
        this.empresaService = empresaService;
        this.springContext = springContext;
    }

    @FXML
    public void initialize() {
        if (txtFiltroEmpresa != null) {
            txtFiltroEmpresa.setPromptText("Filtrar por nome, bairro, cidade ou CEP...");
        }
        carregarEmpresasDoBanco("");
    }

    public void setUsuarioLogado(UsuarioResponse usuario) {
        this.usuarioLogado = usuario;
        atualizarCabecalhoUsuario();
        String termoAtual = txtFiltroEmpresa != null ? txtFiltroEmpresa.getText() : "";
        carregarEmpresasDoBanco(termoAtual);
    }

    @FXML
    void handleFiltrarEmpresas(KeyEvent event) {
        String termo = txtFiltroEmpresa != null ? txtFiltroEmpresa.getText() : "";
        carregarEmpresasDoBanco(termo);
    }

    @FXML
    void handleAbrirPerfilUsuario(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/PerfilUsuario.fxml"));
            loader.setControllerFactory(springContext::getBean);
            Parent root = loader.load();

            Object controller = loader.getController();
            if (usuarioLogado != null) {
                invocarSeExistir(controller, "setUsuarioLogado", usuarioLogado);
                invocarSeExistir(controller, "carregarPerfil", usuarioLogado.id());
            }

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root, 1020, 680));
            stage.setTitle("Meu Perfil - Gestão de Lixo Eletrônico");
            stage.centerOnScreen();
        } catch (IOException e) {
            exibirErro("Não foi possível abrir o perfil do usuário.", e.getMessage());
        }
    }

    private void atualizarCabecalhoUsuario() {
        if (usuarioLogado == null) return;

        String nome = usuarioLogado.nome() != null && !usuarioLogado.nome().isBlank()
                ? usuarioLogado.nome()
                : "Usuário";

        if (lblNomeUsuario != null) {
            lblNomeUsuario.setText(nome);
        }
        if (lblIniciaisUsuario != null) {
            lblIniciaisUsuario.setText(nome.substring(0, 1).toUpperCase(Locale.ROOT));
        }
    }

    private void carregarEmpresasDoBanco(String termoBusca) {
        if (containerEmpresas == null) return;

        Long usuarioId = usuarioLogado != null ? usuarioLogado.id() : null;
        String termo = termoBusca != null ? termoBusca.trim() : "";

        List<EmpresaProximaResponse> porNome = empresaService.filtrarEOrdenarEmpresas(usuarioId, termo, null);
        List<EmpresaProximaResponse> porEndereco = termo.isEmpty()
                ? List.of()
                : empresaService.filtrarEOrdenarEmpresas(usuarioId, null, termo);

        List<EmpresaProximaResponse> empresasExibidas = Stream
                .concat(porNome.stream(), porEndereco.stream())
                .distinct()
                .toList();

        containerEmpresas.getChildren().clear();

        if (empresasExibidas.isEmpty()) {
            Label vazio = new Label("Nenhum ponto de coleta encontrado para o filtro informado.");
            vazio.setFont(Font.font("Verdana", FontWeight.BOLD, 14));
            vazio.setTextFill(Color.web("#334155"));
            containerEmpresas.getChildren().add(vazio);
            return;
        }

        if (lblInfoOrdenacao != null) {
            String sufixo = usuarioId != null
                    ? "ordenados pela distância em relação ao seu endereço"
                    : "cadastrados no sistema";
            lblInfoOrdenacao.setText(empresasExibidas.size() + " ponto(s) de coleta " + sufixo);
        }

        for (EmpresaProximaResponse empresa : empresasExibidas) {
            containerEmpresas.getChildren().add(criarCartaoEmpresa(empresa));
        }
    }

    private VBox criarCartaoEmpresa(EmpresaProximaResponse empresa) {
        VBox card = new VBox(11.0);
        card.setAlignment(Pos.TOP_LEFT);
        card.setMinWidth(280.0);
        card.setPrefWidth(300.0);
        card.setPrefHeight(450.0);
        card.setMaxHeight(470.0);
        card.setPadding(new Insets(18.0));
        card.setStyle(
                "-fx-background-color: #e8f0f5; " +
                "-fx-border-color: #617987; " +
                "-fx-border-width: 2.5; " +
                "-fx-background-radius: 10; " +
                "-fx-border-radius: 10; " +
                "-fx-effect: dropshadow(gaussian, rgba(48,66,58,0.22), 8, 0, 0, 3);"
        );

        Label lblDistancia = new Label(empresa.etiquetaProximidade());
        lblDistancia.setTextFill(Color.WHITE);
        lblDistancia.setFont(Font.font("Verdana", FontWeight.BOLD, 11));
        lblDistancia.setStyle("-fx-background-color: #618775; -fx-background-radius: 12; -fx-padding: 4 10 4 10;");

        Label lblNome = new Label(empresa.nome());
        lblNome.setTextFill(Color.web("#1e293b"));
        lblNome.setFont(Font.font("Verdana", FontWeight.BOLD, 16));
        lblNome.setWrapText(true);

        Label lblEndereco = new Label(empresa.enderecoCompleto());
        lblEndereco.setTextFill(Color.web("#334155"));
        lblEndereco.setFont(Font.font("Verdana", 12));
        lblEndereco.setWrapText(true);

        String textoMateriais = (empresa.materiaisAceitos() != null && !empresa.materiaisAceitos().isEmpty())
                ? "Aceita: " + String.join(", ", empresa.materiaisAceitos())
                : "";

        String textoInstrucoes = (empresa.instrucoesDescarte() != null && !empresa.instrucoesDescarte().isBlank())
                ? empresa.instrucoesDescarte()
                : (empresa.quemSomos() != null && !empresa.quemSomos().isBlank()
                        ? empresa.quemSomos()
                        : "Ponto autorizado para coleta de resíduos eletrônicos.");

        String descricaoFinal = !textoMateriais.isEmpty()
                ? textoMateriais + "\n\n" + textoInstrucoes
                : textoInstrucoes;

        Label lblDescricao = new Label(descricaoFinal);
        lblDescricao.setTextFill(Color.web("#475569"));
        lblDescricao.setFont(Font.font("Verdana", 11.5));
        lblDescricao.setWrapText(true);
        VBox.setVgrow(lblDescricao, Priority.ALWAYS);

        String contato = (empresa.whatsapp() != null && !empresa.whatsapp().isBlank())
                ? "WhatsApp: " + empresa.whatsapp()
                : (empresa.telefone() != null && !empresa.telefone().isBlank()
                        ? "Tel: " + empresa.telefone()
                        : "");

        BigDecimal totalKg = empresa.totalKgDescartado() != null ? empresa.totalKgDescartado() : BigDecimal.ZERO;
        String rodapeInfo = String.format(Locale.forLanguageTag("pt-BR"), "Reciclado: %.1f kg", totalKg);
        if (!contato.isEmpty()) {
            rodapeInfo = contato + "  •  " + rodapeInfo;
        }

        Label lblRodape = new Label(rodapeInfo);
        lblRodape.setTextFill(Color.web("#1e293b"));
        lblRodape.setFont(Font.font("Verdana", FontWeight.BOLD, 10.5));
        lblRodape.setWrapText(true);

        Button btnVerPerfil = new Button("Ver Perfil da Empresa");
        btnVerPerfil.setMaxWidth(Double.MAX_VALUE);
        btnVerPerfil.setTextFill(Color.WHITE);
        btnVerPerfil.setFont(Font.font("Verdana", FontWeight.BOLD, 12));
        btnVerPerfil.setCursor(Cursor.HAND);
        btnVerPerfil.setStyle("-fx-background-color: #617987; -fx-background-radius: 6; -fx-padding: 9 12 9 12;");
        btnVerPerfil.setOnAction(e -> abrirPerfilEmpresa(e, empresa.id()));

        card.getChildren().addAll(lblDistancia, lblNome, lblEndereco, lblDescricao, lblRodape, btnVerPerfil);
        return card;
    }

    private void abrirPerfilEmpresa(ActionEvent event, Long empresaId) {
        try {
            Empresa empresaCompleta = empresaService.buscarEntidadePorId(empresaId);

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/PerfilEmpresa.fxml"));
            loader.setControllerFactory(springContext::getBean);
            Parent root = loader.load();

            Object controller = loader.getController();
            invocarSeExistir(controller, "setEmpresa", empresaCompleta);
            invocarSeExistir(controller, "carregarEmpresa", empresaCompleta);
            invocarSeExistir(controller, "carregarEmpresaPorId", empresaId);

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle(empresaCompleta.getNome() + " - Perfil do Ponto de Coleta");
            stage.centerOnScreen();
        } catch (Exception e) {
            exibirErro("Não foi possível abrir o perfil da empresa.", e.getMessage());
        }
    }

    private void invocarSeExistir(Object alvo, String nomeMetodo, Object parametro) {
        if (alvo == null || parametro == null) return;
        for (Method metodo : alvo.getClass().getMethods()) {
            if (metodo.getName().equals(nomeMetodo)
                    && metodo.getParameterCount() == 1
                    && metodo.getParameterTypes()[0].isAssignableFrom(parametro.getClass())) {
                try {
                    metodo.invoke(alvo, parametro);
                    return;
                } catch (Exception ignored) {
                }
            }
        }
    }

    private void exibirErro(String cabecalho, String detalhe) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erro de Navegação");
        alert.setHeaderText(cabecalho);
        alert.setContentText(detalhe);
        alert.showAndWait();
    }
}