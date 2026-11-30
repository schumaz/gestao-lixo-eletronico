package com.residuos.lixoeletronico.controller;

import com.residuos.lixoeletronico.config.UserSession;
import com.residuos.lixoeletronico.dto.balanco.BalancoMassaResponse;
import com.residuos.lixoeletronico.dto.balanco.ItemInventarioCategoriaDTO;
import com.residuos.lixoeletronico.dto.empresa.EmpresaResponse;
import com.residuos.lixoeletronico.service.BalancoMassaRelatorioService;
import com.residuos.lixoeletronico.service.BalancoMassaService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URL;
import java.time.LocalDate;
import java.util.Locale;
import java.util.ResourceBundle;

@Component
public class BalancoMassaJavaFxController implements Initializable {

    @FXML private Label lblNomeEmpresaHeader;
    @FXML private DatePicker dpDataInicio;
    @FXML private DatePicker dpDataFim;
    @FXML private Label lblStatusMensagem;
    @FXML private Label lblTotalEntradas;
    @FXML private Label lblTotalSaidas;
    @FXML private Label lblTotalInventario;
    @FXML private Label lblTotalPerdas;
    @FXML private Label lblTaxaAproveitamento;
    @FXML private Label lblAuditoriaStatus;
    @FXML private Button btnExportarPdf;
    @FXML private Button btnVoltarPerfil;

    @FXML private TableView<ItemInventarioCategoriaDTO> tblInventario;
    @FXML private TableColumn<ItemInventarioCategoriaDTO, String> colCategoria;
    @FXML private TableColumn<ItemInventarioCategoriaDTO, String> colEntradas;
    @FXML private TableColumn<ItemInventarioCategoriaDTO, String> colEstoque;
    @FXML private TableColumn<ItemInventarioCategoriaDTO, String> colProcessamento;
    @FXML private TableColumn<ItemInventarioCategoriaDTO, String> colInventarioAtual;
    @FXML private TableColumn<ItemInventarioCategoriaDTO, String> colDestinado;
    @FXML private TableColumn<ItemInventarioCategoriaDTO, String> colPerdas;

    private final BalancoMassaService balancoMassaService;
    private final BalancoMassaRelatorioService balancoMassaRelatorioService;
    private final UserSession userSession;
    private final ApplicationContext applicationContext;

    private BalancoMassaResponse ultimoBalancoCalculado;

    public BalancoMassaJavaFxController(
        BalancoMassaService balancoMassaService,
        BalancoMassaRelatorioService balancoMassaRelatorioService,
        UserSession userSession,
        ApplicationContext applicationContext
    ) {
        this.balancoMassaService = balancoMassaService;
        this.balancoMassaRelatorioService = balancoMassaRelatorioService;
        this.userSession = userSession;
        this.applicationContext = applicationContext;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        configurarTabela();
        carregarBalanco(null, null);
    }

    private void configurarTabela() {
        colCategoria.setCellValueFactory(c -> new SimpleStringProperty(
            RegistroRecepcaoController.formatarCategoria(c.getValue().categoria())
        ));
        colEntradas.setCellValueFactory(c -> new SimpleStringProperty(formatarKg(c.getValue().entradasKg())));
        colEstoque.setCellValueFactory(c -> new SimpleStringProperty(formatarKg(c.getValue().emEstoqueKg())));
        colProcessamento.setCellValueFactory(c -> new SimpleStringProperty(formatarKg(c.getValue().emProcessamentoKg())));
        colInventarioAtual.setCellValueFactory(c -> new SimpleStringProperty(formatarKg(c.getValue().inventarioAtualKg())));
        colDestinado.setCellValueFactory(c -> new SimpleStringProperty(formatarKg(c.getValue().destinadoKg())));
        colPerdas.setCellValueFactory(c -> new SimpleStringProperty(formatarKg(c.getValue().perdasKg())));

        tblInventario.setPlaceholder(new Label("Nenhuma movimentação de sucata encontrada no período selecionado."));
    }

    @FXML
    public void handleFiltrar() {
        LocalDate inicio = dpDataInicio != null ? dpDataInicio.getValue() : null;
        LocalDate fim = dpDataFim != null ? dpDataFim.getValue() : null;
        carregarBalanco(inicio, fim);
    }

    @FXML
    public void handleLimparFiltro() {
        if (dpDataInicio != null) dpDataInicio.setValue(null);
        if (dpDataFim != null) dpDataFim.setValue(null);
        carregarBalanco(null, null);
    }

    @FXML
    public void handleExportarPdf() {
        if (ultimoBalancoCalculado == null) {
            exibirMensagem("Carregue os dados do balanço antes de exportar o relatório PDF.", true);
            return;
        }

        try {
            byte[] pdfBytes = balancoMassaRelatorioService.gerarRelatorioPdf(ultimoBalancoCalculado);

            javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
            fileChooser.setTitle("Salvar Relatório de Balanço de Massa");
            fileChooser.getExtensionFilters().add(
                new javafx.stage.FileChooser.ExtensionFilter("Documento PDF (*.pdf)", "*.pdf")
            );
            String nomeSugerido = "balanco-massa-" + LocalDate.now() + ".pdf";
            fileChooser.setInitialFileName(nomeSugerido);

            java.io.File arquivoDestino = fileChooser.showSaveDialog(btnExportarPdf.getScene().getWindow());
            if (arquivoDestino != null) {
                java.nio.file.Files.write(arquivoDestino.toPath(), pdfBytes);
                exibirMensagem("✔ Relatório PDF salvo com sucesso em: " + arquivoDestino.getName(), false);
            }
        } catch (Exception ex) {
            exibirMensagem("Erro ao exportar PDF: " + ex.getMessage(), true);
        }
    }

    private void carregarBalanco(LocalDate dataInicio, LocalDate dataFim) {
        EmpresaResponse empresa = userSession != null ? userSession.getEmpresaLogada() : null;
        if (empresa == null || empresa.id() == null) {
            exibirMensagem("Nenhuma empresa autenticada na sessão.", true);
            return;
        }

        if (lblNomeEmpresaHeader != null) {
            lblNomeEmpresaHeader.setText("Balanço de Massa — " + empresa.nome());
        }

        try {
            BalancoMassaResponse resp = balancoMassaService.calcularBalancoMassa(
                empresa.id(),
                dataInicio,
                dataFim
            );
            this.ultimoBalancoCalculado = resp;
            limparMensagem();
            preencherTela(resp);
        } catch (ResponseStatusException ex) {
            exibirMensagem(ex.getReason() != null ? ex.getReason() : "Erro ao calcular balanço.", true);
        } catch (Exception ex) {
            exibirMensagem("Erro inesperado: " + ex.getMessage(), true);
        }
    }

    private void preencherTela(BalancoMassaResponse resp) {
        lblTotalEntradas.setText(formatarKg(resp.totalEntradasKg()) + " kg");
        lblTotalSaidas.setText(formatarKg(resp.totalDestinadoKg()) + " kg");
        lblTotalInventario.setText(formatarKg(resp.totalInventarioAtualKg()) + " kg");
        lblTotalPerdas.setText(formatarKg(resp.totalPerdasKg()) + " kg");
        lblTaxaAproveitamento.setText(
            String.format(Locale.US, "%.2f%%", resp.taxaAproveitamentoPercentual())
        );

        boolean fechado = resp.diferencaAuditoriaKg().compareTo(BigDecimal.ZERO) == 0;
        lblAuditoriaStatus.setText(
            (fechado ? "✔ Equação auditada: Diferença " : "⚠ Divergência detectada: ")
            + formatarKg(resp.diferencaAuditoriaKg()) + " kg"
        );
        lblAuditoriaStatus.setStyle(
            (fechado ? "-fx-text-fill: #15803D;" : "-fx-text-fill: #DC2626;")
            + " -fx-font-size: 12px; -fx-font-weight: bold;"
        );

        tblInventario.setItems(FXCollections.observableArrayList(resp.itensPorCategoria()));
    }

    private String formatarKg(BigDecimal valor) {
        BigDecimal v = valor != null ? valor : BigDecimal.ZERO;
        return String.format(Locale.US, "%.2f", v);
    }

    private void exibirMensagem(String texto, boolean erro) {
        if (lblStatusMensagem == null) return;
        lblStatusMensagem.setText(texto);
        lblStatusMensagem.setStyle(
            (erro ? "-fx-text-fill: #DC2626;" : "-fx-text-fill: #15803D;")
            + " -fx-font-size: 12px; -fx-font-weight: bold;"
        );
        lblStatusMensagem.setVisible(true);
        lblStatusMensagem.setManaged(true);
    }

    private void limparMensagem() {
        if (lblStatusMensagem == null) return;
        lblStatusMensagem.setVisible(false);
        lblStatusMensagem.setManaged(false);
    }

    @FXML
    public void handleVoltarPerfil() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/PerfilEmpresa.fxml"));
            loader.setControllerFactory(applicationContext::getBean);
            Parent root = loader.load();

            Stage stage = (Stage) btnVoltarPerfil.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Perfil da Empresa - Gestão de Lixo Eletrônico");
            stage.centerOnScreen();
        } catch (IOException e) {
            exibirMensagem("Não foi possível voltar ao perfil: " + e.getMessage(), true);
        }
    }
}