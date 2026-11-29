package com.residuos.lixoeletronico.controller;

<<<<<<< Updated upstream
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

=======
>>>>>>> Stashed changes
import com.residuos.lixoeletronico.config.UserSession;
import com.residuos.lixoeletronico.dto.usuario.ItemHistoricoDTO;
import com.residuos.lixoeletronico.model.Endereco;
import com.residuos.lixoeletronico.model.Usuario;
import com.residuos.lixoeletronico.model.enums.CategoriaMaterial;
import com.residuos.lixoeletronico.model.enums.StatusLote;
import com.residuos.lixoeletronico.service.LoteResiduoService;
import com.residuos.lixoeletronico.service.UsuarioService;
<<<<<<< Updated upstream

import javafx.collections.FXCollections;
=======
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
>>>>>>> Stashed changes
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

@Component
public class PerfilUsuarioController {

<<<<<<< Updated upstream
    @FXML private ImageView imgFotoPerfil;
    @FXML private Label lblNome;
    @FXML private Label lblEndereco;
    @FXML private Label lblEmail;
    @FXML private Label lblTelefone;
    @FXML private Label lblUltimoDeposito;
    @FXML private Label lblMaterialMaisDescartado;
    @FXML private Label lblTotalKg;
    @FXML private ComboBox<CategoriaMaterial> cbFiltroCategoria;
    @FXML private DatePicker dpDataInicio;
    @FXML private DatePicker dpDataFim;
    @FXML private Button btnFiltrarHistorico;
    @FXML private Button btnLimparFiltros;
    @FXML private Label lblMensagemFiltro;
    @FXML private VBox containerHistorico;
    @FXML private Button btnSair;
    @FXML private Button btnVoltarPaginaInicial;
=======
    @FXML
    private ImageView imgFotoPerfil;
>>>>>>> Stashed changes

    @FXML
    private Label lblNome;

    @FXML
    private Label lblEndereco;

    @FXML
    private Label lblEmail;

    @FXML
    private Label lblTelefone;

    @FXML
    private Label lblUltimoDeposito;

    @FXML
    private Label lblMaterialMaisDescartado;

    @FXML
    private Label lblTotalKg;

    @FXML
    private VBox containerHistorico;

    @FXML
    private Button btnSair;

    @FXML
    private Button btnAvaliarCentro;

    private static final DateTimeFormatter DATE_FORMATTER =
        DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final UsuarioService usuarioService;
    private final LoteResiduoService loteResiduoService;
    private final UserSession userSession;
    private final ApplicationContext applicationContext;
    private Long usuarioIdAtual;
<<<<<<< Updated upstream
    private static final Logger LOGGER = LoggerFactory.getLogger(PerfilUsuarioController.class);
=======
    private String nomeUsuarioAtual;
    private static final Logger LOGGER = LoggerFactory.getLogger(
        PerfilUsuarioController.class
    );
>>>>>>> Stashed changes

    @Autowired
    public PerfilUsuarioController(
        UsuarioService usuarioService,
        LoteResiduoService loteResiduoService,
        UserSession userSession,
        ApplicationContext applicationContext
    ) {
        this.usuarioService = usuarioService;
        this.loteResiduoService = loteResiduoService;
        this.userSession = userSession;
        this.applicationContext = applicationContext;
    }

    public PerfilUsuarioController(
        UsuarioService usuarioService,
        LoteResiduoService loteResiduoService
    ) {
        this(usuarioService, loteResiduoService, null, null);
    }

    @FXML
<<<<<<< Updated upstream
    public void initialize() {
        configurarFiltrosHistorico();
    }

    private void configurarFiltrosHistorico() {
        if (cbFiltroCategoria != null) {
            List<CategoriaMaterial> opcoes = new ArrayList<>();
            opcoes.add(null);
            opcoes.addAll(Arrays.asList(CategoriaMaterial.values()));
            cbFiltroCategoria.setItems(FXCollections.observableArrayList(opcoes));
            cbFiltroCategoria.setCellFactory(listView -> criarCelulaCategoriaFiltro());
            cbFiltroCategoria.setButtonCell(criarCelulaCategoriaFiltro());
            cbFiltroCategoria.setValue(null);
        }
        limparMensagemFiltro();
    }

    private ListCell<CategoriaMaterial> criarCelulaCategoriaFiltro() {
        return new ListCell<>() {
            @Override
            protected void updateItem(CategoriaMaterial item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText("Todas as categorias");
                } else {
                    setText(RegistroRecepcaoController.formatarCategoria(item));
                }
            }
        };
    }

    @FXML
    public void handleVoltarPaginaInicial() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/PaginaInicial.fxml"));
            if (applicationContext != null) {
                loader.setControllerFactory(applicationContext::getBean);
            }
            Parent root = loader.load();

            PaginaInicialController paginaInicialController = loader.getController();
            if (userSession != null && userSession.getUsuarioLogado() != null) {
                paginaInicialController.setUsuarioLogado(userSession.getUsuarioLogado());
            }

            Stage stage = (Stage) (btnVoltarPaginaInicial != null && btnVoltarPaginaInicial.getScene() != null
                    ? btnVoltarPaginaInicial.getScene().getWindow()
                    : lblNome.getScene().getWindow());

            stage.setScene(new Scene(root, 1050, 700));
            stage.setTitle("Lugares Perto de Você - Gestão de Lixo Eletrônico");
            stage.centerOnScreen();
        } catch (IOException e) {
            LOGGER.error("Erro ao voltar para a página inicial", e);
        }
    }
=======
    public void initialize() {}
>>>>>>> Stashed changes

    @FXML
    public void handleLogout() {
        if (userSession != null) {
            userSession.logout();
        }

        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/login.fxml")
            );
            if (applicationContext != null) {
                loader.setControllerFactory(applicationContext::getBean);
            }
            Parent root = loader.load();

            Stage stage = (Stage) (
                btnSair != null && btnSair.getScene() != null
                    ? btnSair.getScene().getWindow()
                    : lblNome.getScene().getWindow()
            );

            stage.setScene(new Scene(root, 800, 600));
            stage.setTitle("Login - Gestão de Lixo Eletrônico");
            stage.centerOnScreen();
        } catch (IOException e) {
            LOGGER.error(
                "Erro ao carregar a tela de login ao encerrar sessão",
                e
            );
        }
    }

    @FXML
    public void handleAbrirAvaliacaoCentro() {
        Long usuarioId =
            usuarioIdAtual != null
                ? usuarioIdAtual
                : userSession != null && userSession.getUsuarioLogado() != null
                  ? userSession.getUsuarioLogado().id()
                  : null;
        String nomeUsuario =
            nomeUsuarioAtual != null
                ? nomeUsuarioAtual
                : userSession != null && userSession.getUsuarioLogado() != null
                  ? userSession.getUsuarioLogado().nome()
                  : null;

        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/AvaliarCentro.fxml")
            );
            if (applicationContext != null) {
                loader.setControllerFactory(applicationContext::getBean);
            }
            Parent root = loader.load();

            AvaliarCentroController avaliarController = loader.getController();
            if (usuarioId != null) {
                avaliarController.carregarDados(usuarioId, nomeUsuario);
            }

            Stage stage = (Stage) (
                btnAvaliarCentro != null && btnAvaliarCentro.getScene() != null
                    ? btnAvaliarCentro.getScene().getWindow()
                    : lblNome.getScene().getWindow()
            );

            stage.setScene(new Scene(root));
            stage.setTitle(
                "Avaliar Centro de Coleta - Gestão de Lixo Eletrônico"
            );
            stage.centerOnScreen();
        } catch (IOException e) {
            LOGGER.error(
                "Erro ao abrir a tela de avaliação do centro de coleta",
                e
            );
        }
    }

    public void carregarPerfil(Long usuarioId) {
        this.usuarioIdAtual = usuarioId;
<<<<<<< Updated upstream
        limparCamposFiltro();
=======
>>>>>>> Stashed changes
        Usuario usuario = usuarioService.buscarPorId(usuarioId);
        this.nomeUsuarioAtual = usuario.getNome();
        List<ItemHistoricoDTO> historico =
            loteResiduoService.listarHistoricoPorUsuario(usuarioId);

        double totalKg = loteResiduoService.calcularTotalKg(historico);
        String materialMaisDescartado =
            loteResiduoService.obterMaterialMaisDescartado(historico);

        String ultimoDepositoInfo = null;
        if (!historico.isEmpty()) {
            ItemHistoricoDTO ultimo = historico.get(0);
            String data =
                ultimo.dataDescarte() != null
                    ? ultimo.dataDescarte().format(DATE_FORMATTER)
                    : "";
            ultimoDepositoInfo =
                data + " (" + ultimo.nomeEmpresaDestino() + ")";
        }

        String enderecoFormatado = formatarEndereco(usuario.getEndereco());

        preencherDadosPerfil(
            usuario.getNome(),
            enderecoFormatado,
            usuario.getEmail(),
            usuario.getTelefone(),
            usuario.getUrlFoto(),
            ultimoDepositoInfo,
            materialMaisDescartado,
            totalKg,
            historico
        );
    }

    @FXML
    public void handleFiltrarHistorico() {
        Long usuarioId = resolverUsuarioId();
        if (usuarioId == null) {
            exibirMensagemFiltro("Nenhum usuário autenticado para filtrar o histórico.");
            return;
        }

        CategoriaMaterial categoria = cbFiltroCategoria != null ? cbFiltroCategoria.getValue() : null;
        LocalDate dataInicio = dpDataInicio != null ? dpDataInicio.getValue() : null;
        LocalDate dataFim = dpDataFim != null ? dpDataFim.getValue() : null;

        if (dataInicio != null && dataFim != null && dataInicio.isAfter(dataFim)) {
            exibirMensagemFiltro("A data inicial não pode ser posterior à data final.");
            return;
        }

        limparMensagemFiltro();
        boolean possuiFiltros = categoria != null || dataInicio != null || dataFim != null;

        try {
            List<ItemHistoricoDTO> historico = possuiFiltros
                    ? loteResiduoService.listarHistoricoPorUsuario(usuarioId, categoria, dataInicio, dataFim)
                    : loteResiduoService.listarHistoricoPorUsuario(usuarioId);
            renderizarHistorico(historico, possuiFiltros);
        } catch (ResponseStatusException ex) {
            exibirMensagemFiltro(ex.getReason() != null ? ex.getReason() : "Erro ao filtrar histórico.");
        }
    }

    @FXML
    public void handleLimparFiltros() {
        limparCamposFiltro();
        Long usuarioId = resolverUsuarioId();
        if (usuarioId != null) {
            List<ItemHistoricoDTO> historico = loteResiduoService.listarHistoricoPorUsuario(usuarioId);
            renderizarHistorico(historico, false);
        }
    }

    private Long resolverUsuarioId() {
        if (usuarioIdAtual != null) {
            return usuarioIdAtual;
        }
        if (userSession != null && userSession.getUsuarioLogado() != null) {
            return userSession.getUsuarioLogado().id();
        }
        return null;
    }

    private void limparCamposFiltro() {
        if (cbFiltroCategoria != null) {
            cbFiltroCategoria.setValue(null);
        }
        if (dpDataInicio != null) {
            dpDataInicio.setValue(null);
        }
        if (dpDataFim != null) {
            dpDataFim.setValue(null);
        }
        limparMensagemFiltro();
    }

    private void exibirMensagemFiltro(String mensagem) {
        if (lblMensagemFiltro != null) {
            lblMensagemFiltro.setText(mensagem);
            lblMensagemFiltro.setVisible(true);
            lblMensagemFiltro.setManaged(true);
        }
    }

    private void limparMensagemFiltro() {
        if (lblMensagemFiltro != null) {
            lblMensagemFiltro.setText("");
            lblMensagemFiltro.setVisible(false);
            lblMensagemFiltro.setManaged(false);
        }
    }

    private String formatarEndereco(Endereco end) {
        if (end == null) {
            return "Não informado";
        }
        return String.format(
            "%s, %s - %s, %s - %s",
            end.getLogradouro(),
            end.getNumero(),
            end.getBairro(),
            end.getCidade(),
            end.getUf()
        );
    }

    public void preencherDadosPerfil(
        String nome,
        String endereco,
        String email,
        String telefone,
        String urlFoto,
        String ultimoDepositoInfo,
        String materialMaisDescartado,
        double totalKgDescartado,
        List<ItemHistoricoDTO> historico
    ) {
        lblNome.setText(nome != null ? nome : "Usuário");
        lblEndereco.setText(
            "📍 Endereço: " + (endereco != null ? endereco : "Não informado")
        );
        lblEmail.setText(
            "✉ Email: " + (email != null ? email : "Não informado")
        );
        lblTelefone.setText(
            "📞 Telefone: " + (telefone != null ? telefone : "Não informado")
        );

        if (urlFoto != null && !urlFoto.isBlank()) {
            try {
                imgFotoPerfil.setImage(new Image(urlFoto, true));
            } catch (Exception ignored) {}
        }

        lblUltimoDeposito.setText(
            ultimoDepositoInfo != null && !ultimoDepositoInfo.isBlank()
                ? ultimoDepositoInfo
                : "Nenhum depósito registrado"
        );

        lblMaterialMaisDescartado.setText(
            materialMaisDescartado != null && !materialMaisDescartado.isBlank()
                ? materialMaisDescartado
                : "-"
        );

        lblTotalKg.setText(
            String.format(Locale.US, "%.1f kg", totalKgDescartado)
        );

        renderizarHistorico(historico);
    }

    private void renderizarHistorico(List<ItemHistoricoDTO> historico) {
        renderizarHistorico(historico, false);
    }

    private void renderizarHistorico(List<ItemHistoricoDTO> historico, boolean filtrado) {
        containerHistorico.getChildren().clear();

        if (historico == null || historico.isEmpty()) {
            Label lblVazio = new Label(
<<<<<<< Updated upstream
                    filtrado
                            ? "Nenhum descarte encontrado para os filtros selecionados."
                            : "Nenhum descarte registrado no histórico."
=======
                "Nenhum descarte registrado no histórico."
>>>>>>> Stashed changes
            );
            lblVazio.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 13px;");
            containerHistorico.getChildren().add(lblVazio);
            return;
        }

        for (ItemHistoricoDTO item : historico) {
            containerHistorico.getChildren().add(criarCardHistorico(item));
        }
    }

    private VBox criarCardHistorico(ItemHistoricoDTO item) {
        VBox card = new VBox(6);
        card.setStyle(
            "-fx-background-color: #f9fafb; " +
                "-fx-padding: 12; " +
                "-fx-background-radius: 8; " +
                "-fx-border-color: #e5e7eb; " +
                "-fx-border-radius: 8;"
        );

        HBox topo = new HBox(8);
        topo.setAlignment(Pos.CENTER_LEFT);

        Label lblMaterial = new Label(item.material());
        lblMaterial.setStyle(
            "-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #111827;"
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

<<<<<<< Updated upstream
        Label lblStatus = criarBadgeStatus(item.status());

        Label lblPeso = new Label(String.format(Locale.US, "%.2f kg", item.pesoKg()));
        lblPeso.setStyle(
                "-fx-background-color: #f3f4f6; " +
                "-fx-text-fill: #1f2937; " +
=======
        Label lblPeso = new Label(
            String.format(Locale.US, "%.2f kg", item.pesoKg())
        );
        lblPeso.setStyle(
            "-fx-background-color: #dcfce7; " +
                "-fx-text-fill: #166534; " +
>>>>>>> Stashed changes
                "-fx-font-weight: bold; " +
                "-fx-font-size: 11px; " +
                "-fx-padding: 3 8; " +
                "-fx-background-radius: 12;"
        );

        topo.getChildren().addAll(lblMaterial, spacer, lblStatus, lblPeso);

        HBox rodape = new HBox(10);
        rodape.setAlignment(Pos.CENTER_LEFT);

        Label lblDestino = new Label("Destino: " + item.nomeEmpresaDestino());
        lblDestino.setStyle("-fx-font-size: 12px; -fx-text-fill: #4b5563;");

        Region spacerRodape = new Region();
        HBox.setHgrow(spacerRodape, Priority.ALWAYS);

        String dataFormatada =
            item.dataDescarte() != null
                ? item.dataDescarte().format(DATE_FORMATTER)
                : "";
        Label lblData = new Label(dataFormatada);
        lblData.setStyle("-fx-font-size: 11px; -fx-text-fill: #6b7280;");

        rodape.getChildren().addAll(lblDestino, spacerRodape, lblData);

        card.getChildren().addAll(topo, rodape);
        return card;
    }
<<<<<<< Updated upstream

    private Label criarBadgeStatus(StatusLote status) {
        Label badge = new Label(formatarStatus(status));
        badge.setStyle(obterEstiloBadgeStatus(status));
        badge.getStyleClass().addAll("status-badge", obterClasseEstiloStatus(status));
        return badge;
    }

    public static String formatarStatus(StatusLote status) {
        if (status == null) {
            return "Status não informado";
        }
        return switch (status) {
            case EM_ESTOQUE -> "Em Estoque";
            case EM_PROCESSAMENTO -> "Em Processamento";
            case DESTINADO -> "Destinado";
        };
    }

    public static String obterEstiloBadgeStatus(StatusLote status) {
        String cores;
        if (status == null) {
            cores = "-fx-background-color: #f3f4f6; -fx-text-fill: #4b5563; -fx-border-color: #e5e7eb;";
        } else {
            cores = switch (status) {
                case EM_ESTOQUE -> "-fx-background-color: #fef3c7; -fx-text-fill: #92400e; -fx-border-color: #fde68a;";
                case EM_PROCESSAMENTO -> "-fx-background-color: #dbeafe; -fx-text-fill: #1e40af; -fx-border-color: #bfdbfe;";
                case DESTINADO -> "-fx-background-color: #dcfce7; -fx-text-fill: #166534; -fx-border-color: #bbf7d0;";
            };
        }
        return cores +
                " -fx-font-weight: bold; -fx-font-size: 11px; -fx-padding: 3 9; " +
                "-fx-background-radius: 12; -fx-border-radius: 12;";
    }

    private static String obterClasseEstiloStatus(StatusLote status) {
        if (status == null) {
            return "status-indefinido";
        }
        return switch (status) {
            case EM_ESTOQUE -> "status-em-estoque";
            case EM_PROCESSAMENTO -> "status-em-processamento";
            case DESTINADO -> "status-destinado";
        };
    }
}
=======
}
>>>>>>> Stashed changes
