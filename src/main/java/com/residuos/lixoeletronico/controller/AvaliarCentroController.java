package com.residuos.lixoeletronico.controller;

import com.residuos.lixoeletronico.config.UserSession;
import com.residuos.lixoeletronico.dto.avaliacao.AvaliacaoCreateRequest;
import com.residuos.lixoeletronico.dto.avaliacao.AvaliacaoResponse;
import com.residuos.lixoeletronico.dto.avaliacao.CentroAvaliavelResponse;
import com.residuos.lixoeletronico.dto.avaliacao.ResumoAvaliacaoResponse;
import com.residuos.lixoeletronico.dto.usuario.UsuarioResponse;
import com.residuos.lixoeletronico.service.AvaliacaoService;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class AvaliarCentroController implements Initializable {

    @FXML
    private Label lblNomeUsuarioHeader;

    @FXML
    private ComboBox<CentroAvaliavelResponse> cbCentroColeta;

    @FXML
    private Button btnEstrela1;

    @FXML
    private Button btnEstrela2;

    @FXML
    private Button btnEstrela3;

    @FXML
    private Button btnEstrela4;

    @FXML
    private Button btnEstrela5;

    @FXML
    private Label lblNotaSelecionada;

    @FXML
    private TextArea txtComentario;

    @FXML
    private Label lblMensagem;

    @FXML
    private Button btnEnviarAvaliacao;

    @FXML
    private Button btnLimpar;

    @FXML
    private Button btnVoltarPerfil;

    @FXML
    private Label lblNomeCentroResumo;

    @FXML
    private Label lblMediaCentro;

    @FXML
    private Label lblEstrelasCentro;

    @FXML
    private Label lblTotalAvaliacoesCentro;

    @FXML
    private TableView<CentroAvaliavelResponse> tblCentrosVisitados;

    @FXML
    private TableColumn<CentroAvaliavelResponse, String> colCentro;

    @FXML
    private TableColumn<CentroAvaliavelResponse, String> colRecepcoes;

    @FXML
    private TableColumn<CentroAvaliavelResponse, String> colStatus;

    private final AvaliacaoService avaliacaoService;
    private final UserSession userSession;
    private final ApplicationContext applicationContext;

    private Long usuarioIdAtual;
    private String nomeUsuarioAtual;
    private Integer notaSelecionada;

    public AvaliarCentroController(
        AvaliacaoService avaliacaoService,
        UserSession userSession,
        ApplicationContext applicationContext
    ) {
        this.avaliacaoService = avaliacaoService;
        this.userSession = userSession;
        this.applicationContext = applicationContext;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        configurarComboBox();
        configurarTabela();
        atualizarVisualEstrelas(null);

        UsuarioResponse usuario =
            userSession != null ? userSession.getUsuarioLogado() : null;
        if (usuario != null) {
            carregarDados(usuario.id(), usuario.nome());
        }
    }

    public void carregarDados(Long usuarioId, String nomeUsuario) {
        this.usuarioIdAtual = usuarioId;
        this.nomeUsuarioAtual = nomeUsuario;

        if (lblNomeUsuarioHeader != null) {
            lblNomeUsuarioHeader.setText(
                nomeUsuario != null && !nomeUsuario.isBlank()
                    ? nomeUsuario
                    : "Usuário"
            );
        }

        if (usuarioId == null) {
            exibirErro("Nenhum usuário autenticado na sessão.");
            return;
        }

        List<CentroAvaliavelResponse> centros =
            avaliacaoService.listarCentrosAvaliaveisPorUsuario(usuarioId);
        if (cbCentroColeta != null) {
            cbCentroColeta.setItems(FXCollections.observableArrayList(centros));
        }
        if (tblCentrosVisitados != null) {
            tblCentrosVisitados.setItems(
                FXCollections.observableArrayList(centros)
            );
        }

        if (centros.isEmpty()) {
            atualizarEstadoSemCentros();
            return;
        }

        CentroAvaliavelResponse primeiroPendente = centros
            .stream()
            .filter(c -> !c.jaAvaliado())
            .findFirst()
            .orElse(centros.get(0));

        if (cbCentroColeta != null) {
            if (!primeiroPendente.equals(cbCentroColeta.getValue())) {
                cbCentroColeta.setValue(primeiroPendente);
            } else {
                aoSelecionarCentro(primeiroPendente);
            }
        } else {
            aoSelecionarCentro(primeiroPendente);
        }
    }

    private void configurarComboBox() {
        if (cbCentroColeta == null) {
            return;
        }

        cbCentroColeta.setConverter(
            new StringConverter<>() {
                @Override
                public String toString(CentroAvaliavelResponse centro) {
                    if (centro == null) {
                        return "";
                    }
                    if (centro.jaAvaliado()) {
                        return (
                            centro.nomeEmpresa() +
                            " — Já avaliado (★ " +
                            centro.notaUsuario() +
                            ")"
                        );
                    }
                    String sufixo =
                        centro.totalRecepcoesDoUsuario() == 1
                            ? "recepção"
                            : "recepções";
                    return (
                        centro.nomeEmpresa() +
                        " (" +
                        centro.totalRecepcoesDoUsuario() +
                        " " +
                        sufixo +
                        ")"
                    );
                }

                @Override
                public CentroAvaliavelResponse fromString(String string) {
                    return null;
                }
            }
        );

        cbCentroColeta
            .valueProperty()
            .addListener((obs, antigo, novo) -> aoSelecionarCentro(novo));
    }

    private void configurarTabela() {
        if (colCentro != null) {
            colCentro.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().nomeEmpresa())
            );
        }
        if (colRecepcoes != null) {
            colRecepcoes.setCellValueFactory(cell ->
                new SimpleStringProperty(
                    String.valueOf(cell.getValue().totalRecepcoesDoUsuario())
                )
            );
        }
        if (colStatus != null) {
            colStatus.setCellValueFactory(cell ->
                new SimpleStringProperty(
                    cell.getValue().jaAvaliado()
                        ? "Avaliado (★ " + cell.getValue().notaUsuario() + ")"
                        : "Pendente"
                )
            );
        }
        if (tblCentrosVisitados != null) {
            tblCentrosVisitados
                .getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, antigo, novo) -> {
                    if (novo != null && cbCentroColeta != null) {
                        cbCentroColeta.setValue(novo);
                    }
                });
        }
    }

    private void aoSelecionarCentro(CentroAvaliavelResponse centro) {
        if (centro == null) {
            if (lblNomeCentroResumo != null) lblNomeCentroResumo.setText(
                "Selecione um centro de coleta"
            );
            if (lblMediaCentro != null) lblMediaCentro.setText("--");
            if (lblEstrelasCentro != null) lblEstrelasCentro.setText("☆☆☆☆☆");
            if (
                lblTotalAvaliacoesCentro != null
            ) lblTotalAvaliacoesCentro.setText("(0 avaliações)");
            return;
        }

        ResumoAvaliacaoResponse resumo = avaliacaoService.obterResumoAvaliacoes(
            centro.empresaId()
        );
        if (lblNomeCentroResumo != null) {
            lblNomeCentroResumo.setText(centro.nomeEmpresa());
        }
        if (resumo.totalAvaliacoes() == 0) {
            if (lblMediaCentro != null) lblMediaCentro.setText("Sem nota");
            if (lblEstrelasCentro != null) lblEstrelasCentro.setText("☆☆☆☆☆");
            if (
                lblTotalAvaliacoesCentro != null
            ) lblTotalAvaliacoesCentro.setText("(0 avaliações)");
        } else {
            double media =
                resumo.mediaNota() != null ? resumo.mediaNota() : 0.0;
            if (lblMediaCentro != null) lblMediaCentro.setText(
                String.format(Locale.US, "%.1f / 5.0", media)
            );
            if (lblEstrelasCentro != null) lblEstrelasCentro.setText(
                PerfilEmpresaController.gerarEstrelas((int) Math.round(media))
            );
            if (lblTotalAvaliacoesCentro != null) {
                String sufixo =
                    resumo.totalAvaliacoes() == 1 ? "avaliação" : "avaliações";
                lblTotalAvaliacoesCentro.setText(
                    "(" + resumo.totalAvaliacoes() + " " + sufixo + ")"
                );
            }
        }

        if (btnEnviarAvaliacao != null) {
            btnEnviarAvaliacao.setDisable(centro.jaAvaliado());
        }
        if (centro.jaAvaliado()) {
            exibirAvisoInformativo(
                "Você já avaliou " +
                    centro.nomeEmpresa() +
                    " com nota " +
                    centro.notaUsuario() +
                    "/5."
            );
        } else if (
            lblMensagem != null &&
            lblMensagem.getText() != null &&
            lblMensagem.getText().startsWith("Você já avaliou")
        ) {
            lblMensagem.setText("");
        }
    }

    private void atualizarEstadoSemCentros() {
        if (btnEnviarAvaliacao != null) {
            btnEnviarAvaliacao.setDisable(true);
        }
        if (lblNomeCentroResumo != null) lblNomeCentroResumo.setText(
            "Nenhum centro recepcionado"
        );
        if (lblMediaCentro != null) lblMediaCentro.setText("--");
        if (lblEstrelasCentro != null) lblEstrelasCentro.setText("☆☆☆☆☆");
        if (lblTotalAvaliacoesCentro != null) lblTotalAvaliacoesCentro.setText(
            "(0 avaliações)"
        );
        exibirAvisoInformativo(
            "Você ainda não possui descartes recepcionados por centros de coleta."
        );
    }

    @FXML
    public void handleSelecionarEstrela1() {
        selecionarNota(1);
    }

    @FXML
    public void handleSelecionarEstrela2() {
        selecionarNota(2);
    }

    @FXML
    public void handleSelecionarEstrela3() {
        selecionarNota(3);
    }

    @FXML
    public void handleSelecionarEstrela4() {
        selecionarNota(4);
    }

    @FXML
    public void handleSelecionarEstrela5() {
        selecionarNota(5);
    }

    public void selecionarNota(Integer nota) {
        this.notaSelecionada = nota;
        atualizarVisualEstrelas(nota);
    }

    private void atualizarVisualEstrelas(Integer nota) {
        List<Button> estrelas = List.of(
            btnEstrela1,
            btnEstrela2,
            btnEstrela3,
            btnEstrela4,
            btnEstrela5
        );
        int valor = nota != null ? nota : 0;

        for (int i = 0; i < estrelas.size(); i++) {
            Button btn = estrelas.get(i);
            if (btn == null) continue;
            boolean ativa = i + 1 <= valor;
            btn.setText(ativa ? "★" : "☆");
            btn.setStyle(
                "-fx-background-color: transparent; -fx-font-size: 24px; -fx-cursor: hand; -fx-padding: 0 4 0 4; " +
                    (ativa
                        ? "-fx-text-fill: #F59E0B;"
                        : "-fx-text-fill: #CBD5E1;")
            );
        }

        if (lblNotaSelecionada != null) {
            if (valor == 0) {
                lblNotaSelecionada.setText("Selecione uma nota");
            } else {
                String sufixo = valor == 1 ? "estrela" : "estrelas";
                lblNotaSelecionada.setText(valor + " de 5 " + sufixo);
            }
        }
    }

    @FXML
    public void handleEnviarAvaliacao() {
        if (usuarioIdAtual == null) {
            exibirErro("Sessão inválida. Faça login novamente.");
            return;
        }

        CentroAvaliavelResponse centro =
            cbCentroColeta != null ? cbCentroColeta.getValue() : null;
        if (centro == null) {
            exibirErro("Selecione um centro de coleta para avaliar.");
            return;
        }
        if (centro.jaAvaliado()) {
            exibirErro("Você já avaliou este centro de coleta.");
            return;
        }
        if (
            notaSelecionada == null ||
            notaSelecionada < 1 ||
            notaSelecionada > 5
        ) {
            exibirErro("Selecione uma nota de 1 a 5 estrelas.");
            return;
        }

        String comentario =
            txtComentario != null && txtComentario.getText() != null
                ? txtComentario.getText().trim()
                : null;
        if (comentario != null && comentario.length() > 1000) {
            exibirErro("O comentário deve ter no máximo 1000 caracteres.");
            return;
        }

        try {
            AvaliacaoCreateRequest request = new AvaliacaoCreateRequest(
                usuarioIdAtual,
                nomeUsuarioAtual,
                notaSelecionada,
                comentario
            );
            AvaliacaoResponse salva = avaliacaoService.registrarAvaliacao(
                centro.empresaId(),
                request
            );

            limparCamposAvaliacao();
            carregarDados(usuarioIdAtual, nomeUsuarioAtual);
            selecionarCentroPorId(centro.empresaId());
            exibirSucesso(
                "Avaliação #" +
                    salva.id() +
                    " enviada com sucesso (" +
                    salva.nota() +
                    "/5 estrelas)!"
            );
        } catch (ResponseStatusException e) {
            String motivo =
                e.getReason() != null
                    ? e.getReason()
                    : "Não foi possível registrar a avaliação.";
            exibirErro(motivo);
        } catch (Exception e) {
            exibirErro("Erro ao registrar avaliação: " + e.getMessage());
        }
    }

    private void selecionarCentroPorId(Long empresaId) {
        if (cbCentroColeta == null || empresaId == null) {
            return;
        }
        cbCentroColeta
            .getItems()
            .stream()
            .filter(c -> empresaId.equals(c.empresaId()))
            .findFirst()
            .ifPresent(c -> {
                if (!c.equals(cbCentroColeta.getValue())) {
                    cbCentroColeta.setValue(c);
                } else {
                    aoSelecionarCentro(c);
                }
            });
    }

    @FXML
    public void handleLimpar() {
        limparCamposAvaliacao();
        if (lblMensagem != null) {
            lblMensagem.setText("");
        }
    }

    private void limparCamposAvaliacao() {
        selecionarNota(null);
        if (txtComentario != null) {
            txtComentario.clear();
        }
    }

    @FXML
    public void handleVoltarPerfil() {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/PerfilUsuario.fxml")
            );
            if (applicationContext != null) {
                loader.setControllerFactory(applicationContext::getBean);
            }
            Parent root = loader.load();

            PerfilUsuarioController perfilController = loader.getController();
            if (usuarioIdAtual != null) {
                perfilController.carregarPerfil(usuarioIdAtual);
            }

            Stage stage = (Stage) btnVoltarPerfil.getScene().getWindow();
            stage.setScene(new Scene(root, 1020, 680));
            stage.setTitle("Perfil do Usuário - Gestão de Lixo Eletrônico");
            stage.centerOnScreen();
        } catch (IOException e) {
            exibirErro("Não foi possível voltar ao perfil: " + e.getMessage());
        }
    }

    private void exibirErro(String mensagem) {
        if (lblMensagem != null) {
            lblMensagem.setStyle(
                "-fx-text-fill: #C62828; -fx-font-size: 12px; -fx-font-weight: bold;"
            );
            lblMensagem.setText(mensagem);
        }
    }

    private void exibirSucesso(String mensagem) {
        if (lblMensagem != null) {
            lblMensagem.setStyle(
                "-fx-text-fill: #2E7D32; -fx-font-size: 12px; -fx-font-weight: bold;"
            );
            lblMensagem.setText(mensagem);
        }
    }

    private void exibirAvisoInformativo(String mensagem) {
        if (lblMensagem != null) {
            lblMensagem.setStyle(
                "-fx-text-fill: #1E40AF; -fx-font-size: 12px; -fx-font-weight: bold;"
            );
            lblMensagem.setText(mensagem);
        }
    }
}
