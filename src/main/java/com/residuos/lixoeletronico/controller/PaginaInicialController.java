package com.residuos.lixoeletronico.controller;

import java.io.IOException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.residuos.lixoeletronico.config.UserSession;
import com.residuos.lixoeletronico.dto.empresa.BuscaEmpresasResponse;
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
import javafx.scene.text.TextAlignment;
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
    private final UserSession userSession;

    private UsuarioResponse usuarioLogado;

    public PaginaInicialController(EmpresaService empresaService, ApplicationContext springContext) {
        this(empresaService, springContext, null);
    }

    @Autowired
    public PaginaInicialController(
            EmpresaService empresaService,
            ApplicationContext springContext,
            UserSession userSession
    ) {
        this.empresaService = empresaService;
        this.springContext = springContext;
        this.userSession = userSession;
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

    @FXML
    void handleLogout(ActionEvent event) {
        if (userSession != null) {
            userSession.logout();
        }
        usuarioLogado = null;

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
            if (springContext != null) {
                loader.setControllerFactory(springContext::getBean);
            }
            Parent root = loader.load();

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root, 800, 600));
            stage.setTitle("Login - Gestão de Lixo Eletrônico");
            stage.centerOnScreen();
        } catch (IOException e) {
            exibirErro("Não foi possível encerrar a sessão.", e.getMessage());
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

        containerEmpresas.getChildren().clear();

        try {
            BuscaEmpresasResponse buscaNome = empresaService.buscarEmpresasComStatus(usuarioId, termo, null);
            List<EmpresaProximaResponse> empresasExibidas;

            if (termo.isEmpty()) {
                empresasExibidas = buscaNome.empresas();
            } else {
                BuscaEmpresasResponse buscaEndereco = empresaService.buscarEmpresasComStatus(usuarioId, null, termo);
                Map<Long, EmpresaProximaResponse> unicas = new LinkedHashMap<>();
                for (EmpresaProximaResponse emp : buscaNome.empresas()) {
                    unicas.put(emp.id(), emp);
                }
                for (EmpresaProximaResponse emp : buscaEndereco.empresas()) {
                    unicas.putIfAbsent(emp.id(), emp);
                }
                empresasExibidas = List.copyOf(unicas.values());
            }

            // Estado vazio 1: nenhuma empresa cadastrada no banco de dados
            if (buscaNome.totalCadastradas() == 0) {
                atualizarBannerOrdenacao("Nenhum ponto de coleta cadastrado no sistema.", true);
                containerEmpresas.getChildren().add(criarPainelEstado(
                        "Nenhum ponto de coleta cadastrado",
                        "Ainda não existem empresas receptoras registradas no sistema. Tente atualizar mais tarde.",
                        "Atualizar lista",
                        () -> carregarEmpresasDoBanco("")
                ));
                return;
            }

            // Estado vazio 2: empresas existem no banco, mas o filtro não encontrou resultados
            if (empresasExibidas.isEmpty()) {
                atualizarBannerOrdenacao(
                        "0 resultados para \"" + termo + "\" (de " + buscaNome.totalCadastradas() + " pontos cadastrados).",
                        true
                );
                containerEmpresas.getChildren().add(criarPainelEstado(
                        "Nenhum ponto encontrado para o filtro",
                        "Não encontramos pontos de coleta correspondentes a \"" + termo + "\". Verifique a ortografia ou limpe o filtro.",
                        "Limpar filtro",
                        () -> {
                            if (txtFiltroEmpresa != null) {
                                txtFiltroEmpresa.clear();
                            }
                            carregarEmpresasDoBanco("");
                        }
                ));
                return;
            }

            // Aviso de localização do usuário indisponível / endereço incompleto
            if (!buscaNome.localizacaoUsuarioDisponivel() && buscaNome.avisoLocalizacao() != null) {
                atualizarBannerOrdenacao(
                        buscaNome.avisoLocalizacao() + " (" + empresasExibidas.size() + " ponto(s) exibido(s))",
                        true
                );
            } else {
                atualizarBannerOrdenacao(
                        empresasExibidas.size() + " ponto(s) de coleta ordenados pela proximidade com o seu endereço",
                        false
                );
            }

            for (EmpresaProximaResponse empresa : empresasExibidas) {
                containerEmpresas.getChildren().add(criarCartaoEmpresa(empresa));
            }
        } catch (Exception ex) {
            atualizarBannerOrdenacao("Falha ao consultar os pontos de coleta.", true);
            containerEmpresas.getChildren().add(criarPainelEstado(
                    "Erro ao carregar pontos de coleta",
                    "Não foi possível conectar ao banco de dados ou calcular a localização neste momento.",
                    "Tentar novamente",
                    () -> carregarEmpresasDoBanco(termo)
            ));
        }
    }

    private void atualizarBannerOrdenacao(String mensagem, boolean alerta) {
        if (lblInfoOrdenacao == null) return;
        lblInfoOrdenacao.setText(mensagem);
        lblInfoOrdenacao.setTextFill(Color.web(alerta ? "#9A3412" : "#334155"));
    }

    private VBox criarPainelEstado(String titulo, String descricao, String textoBotao, Runnable acaoBotao) {
        VBox painel = new VBox(14.0);
        painel.setAlignment(Pos.CENTER);
        painel.setMinWidth(420.0);
        painel.setMaxWidth(520.0);
        painel.setPadding(new Insets(28.0));
        painel.setStyle(
                "-fx-background-color: #f8fafc; " +
                "-fx-border-color: #617987; " +
                "-fx-border-width: 2; " +
                "-fx-background-radius: 12; " +
                "-fx-border-radius: 12;"
        );

        Label lblTitulo = new Label(titulo);
        lblTitulo.setFont(Font.font("Verdana", FontWeight.BOLD, 16));
        lblTitulo.setTextFill(Color.web("#1e293b"));
        lblTitulo.setWrapText(true);
        lblTitulo.setTextAlignment(TextAlignment.CENTER);

        Label lblDesc = new Label(descricao);
        lblDesc.setFont(Font.font("Verdana", 12.5));
        lblDesc.setTextFill(Color.web("#475569"));
        lblDesc.setWrapText(true);
        lblDesc.setTextAlignment(TextAlignment.CENTER);

        Button btnAcao = new Button(textoBotao);
        btnAcao.setTextFill(Color.WHITE);
        btnAcao.setFont(Font.font("Verdana", FontWeight.BOLD, 12));
        btnAcao.setCursor(Cursor.HAND);
        btnAcao.setStyle("-fx-background-color: #617987; -fx-background-radius: 6; -fx-padding: 9 18 9 18;");
        btnAcao.setOnAction(e -> acaoBotao.run());

        painel.getChildren().addAll(lblTitulo, lblDesc, btnAcao);
        return painel;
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

        String corBadge = empresa.localizacaoDisponivel() ? "#618775" : "#64748B";
        Label lblDistancia = new Label(empresa.etiquetaProximidade());
        lblDistancia.setTextFill(Color.WHITE);
        lblDistancia.setFont(Font.font("Verdana", FontWeight.BOLD, 11));
        lblDistancia.setStyle("-fx-background-color: " + corBadge + "; -fx-background-radius: 12; -fx-padding: 4 10 4 10;");

        Label lblNome = new Label(empresa.nome());
        lblNome.setTextFill(Color.web("#1e293b"));
        lblNome.setFont(Font.font("Verdana", FontWeight.BOLD, 16));
        lblNome.setWrapText(true);

        Label lblEndereco = new Label(empresa.enderecoCompleto());
        lblEndereco.setTextFill(Color.web(empresa.localizacaoDisponivel() ? "#334155" : "#64748B"));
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