package com.residuos.lixoeletronico.controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URL;
import java.time.DayOfWeek;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import com.residuos.lixoeletronico.config.UserSession;
import com.residuos.lixoeletronico.dto.avaliacao.AvaliacaoCreateRequest;
import com.residuos.lixoeletronico.dto.avaliacao.AvaliacaoResponse;
import com.residuos.lixoeletronico.dto.avaliacao.ResumoAvaliacaoResponse;
import com.residuos.lixoeletronico.dto.empresa.ContatoDTO;
import com.residuos.lixoeletronico.dto.empresa.EmpresaMapper;
import com.residuos.lixoeletronico.dto.empresa.EmpresaProximaResponse;
import com.residuos.lixoeletronico.dto.empresa.EmpresaResponse;
import com.residuos.lixoeletronico.dto.empresa.EnderecoDTO;
import com.residuos.lixoeletronico.dto.empresa.HorarioFuncionamentoDTO;
import com.residuos.lixoeletronico.dto.usuario.UsuarioResponse;
import com.residuos.lixoeletronico.model.Empresa;
import com.residuos.lixoeletronico.service.AvaliacaoService;
import com.residuos.lixoeletronico.service.EmpresaService;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

@Component
public class PerfilEmpresaController implements Initializable {

    @FXML
    private Label lblNomeEmpresa;

    @FXML
    private Button btnRegistrarRecepcao;

    @FXML
    private Button btnSairOuVoltar;

    @FXML
    private Label lblQuemSomos;

    @FXML
    private Label lblPorQueReciclamos;

    @FXML
    private Label lblPasso1Descarte;

    @FXML
    private Label lblPasso2Descarte;

    @FXML
    private Label lblListaEnderecos;

    @FXML
    private Label lblStatToneladas;

    @FXML
    private Label lblStatToneladasDesc;

    @FXML
    private Label lblSloganEmpresa;

    @FXML
    private Label lblWhatsapp;

    @FXML
    private Label lblEmail;

    @FXML
    private Label lblEndereco;

    @FXML
    private Label lblHorarioSemana;

    @FXML
    private Label lblHorarioSabado;

    @FXML
    private Label lblHorarioDomingo;

    @FXML
    private Label lblNotaMedia;

    @FXML
    private Label lblEstrelasNota;

    @FXML
    private Label lblTotalAvaliacoes;

    @FXML
    private VBox vboxComentariosAvaliacoes;

    @FXML
    private VBox boxFormularioAvaliacao;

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
    private Button btnBalancoMassa;

    @FXML
    private TextArea txtComentarioAvaliacao;

    @FXML
    private Label lblStatusAvaliacao;

    private final UserSession userSession;
    private final ApplicationContext applicationContext;
    private final AvaliacaoService avaliacaoService;

    @Autowired(required = false)
    private EmpresaService empresaService;

    private EmpresaResponse empresaAtual;
    private int notaSelecionada = 0;

    public PerfilEmpresaController(
        UserSession userSession,
        ApplicationContext applicationContext
    ) {
        this(userSession, applicationContext, null);
    }

    @Autowired
    public PerfilEmpresaController(
        UserSession userSession,
        ApplicationContext applicationContext,
        AvaliacaoService avaliacaoService
    ) {
        this.userSession = userSession;
        this.applicationContext = applicationContext;
        this.avaliacaoService = avaliacaoService;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        configurarModoSessao();
        atualizarEstrelasFormulario(0);

        EmpresaResponse empresa = userSession != null ? userSession.getEmpresaLogada() : null;
        if (empresa != null) {
            this.empresaAtual = empresa;
            preencherDadosPerfil(empresa);
            carregarAvaliacoesEmpresa(empresa.id());
        }
    }

    private void configurarModoSessao() {
        boolean usuarioConectado = userSession != null && userSession.getUsuarioLogado() != null;
        boolean empresaConectada = !usuarioConectado && userSession != null && userSession.getEmpresaLogada() != null;

        if (btnRegistrarRecepcao != null) {
            btnRegistrarRecepcao.setText("Registrar Recepção");
            btnRegistrarRecepcao.setVisible(empresaConectada);
            btnRegistrarRecepcao.setManaged(empresaConectada);
        }

        if (btnSairOuVoltar != null) {
            btnSairOuVoltar.setText(usuarioConectado ? "Voltar à Página Inicial" : "Sair");
        }

        if (boxFormularioAvaliacao != null) {
            boxFormularioAvaliacao.setVisible(usuarioConectado);
            boxFormularioAvaliacao.setManaged(usuarioConectado);
        }

        if (btnBalancoMassa != null) {
            btnBalancoMassa.setVisible(empresaConectada);
            btnBalancoMassa.setManaged(empresaConectada);
        }
    }

    public void carregarEmpresa(Empresa empresa) {
        if (empresa == null) {
            return;
        }

        configurarModoSessao();
        atualizarEstrelasFormulario(0);

        EmpresaResponse response = (empresaService != null && empresa.getId() != null)
                ? empresaService.buscarPerfilPorId(empresa.getId())
                : EmpresaMapper.toResponse(empresa);

        this.empresaAtual = response;
        preencherDadosPerfil(response);
        carregarAvaliacoesEmpresa(response.id());
    }

    public void carregarEmpresaPorId(Long empresaId) {
        if (empresaId == null) {
            return;
        }

        configurarModoSessao();
        atualizarEstrelasFormulario(0);

        if (empresaService != null) {
            EmpresaResponse response = empresaService.buscarPerfilPorId(empresaId);
            this.empresaAtual = response;
            preencherDadosPerfil(response);
        }
        carregarAvaliacoesEmpresa(empresaId);
    }

    public void preencherDadosPerfil(EmpresaResponse empresa) {
        this.empresaAtual = empresa;

        if (lblNomeEmpresa != null && empresa.nome() != null && !empresa.nome().isBlank()) {
            lblNomeEmpresa.setText(empresa.nome());
        }

        if (
            lblQuemSomos != null &&
            empresa.quemSomos() != null &&
            !empresa.quemSomos().isBlank()
        ) {
            lblQuemSomos.setText(empresa.quemSomos());
        }

        if (
            lblPorQueReciclamos != null &&
            empresa.porQueReciclamos() != null &&
            !empresa.porQueReciclamos().isBlank()
        ) {
            lblPorQueReciclamos.setText(empresa.porQueReciclamos());
        }

        if (
            lblPasso1Descarte != null &&
            empresa.instrucoesDescarte() != null &&
            !empresa.instrucoesDescarte().isBlank()
        ) {
            lblPasso1Descarte.setText(empresa.instrucoesDescarte());
        }

        if (lblEmail != null && empresa.email() != null) {
            lblEmail.setText(empresa.email());
        }

        ContatoDTO contato = empresa.contato();
        if (contato != null) {
            if (
                lblWhatsapp != null &&
                contato.whatsapp() != null &&
                !contato.whatsapp().isBlank()
            ) {
                lblWhatsapp.setText("WhatsApp: " + contato.whatsapp());
            } else if (
                lblWhatsapp != null &&
                contato.telefone() != null &&
                !contato.telefone().isBlank()
            ) {
                lblWhatsapp.setText("Telefone: " + contato.telefone());
            }
        }

        EnderecoDTO endereco = empresa.endereco();
        String endFormatado = "";
        if (endereco != null) {
            endFormatado = EmpresaProximaResponse.formatarEndereco(
                    endereco.logradouro() != null ? endereco.logradouro().trim() : "",
                    endereco.numero() != null ? endereco.numero().trim() : "",
                    endereco.bairro() != null ? endereco.bairro().trim() : "",
                    endereco.cidade() != null ? endereco.cidade().trim() : "",
                    endereco.uf() != null ? endereco.uf().trim() : "",
                    endereco.cep() != null ? endereco.cep().trim() : ""
            );
        }

        boolean possuiEnderecoValido = !endFormatado.isBlank()
                && !"Endereço não cadastrado".equals(endFormatado)
                && !"Endereço não informado".equals(endFormatado);

        if (possuiEnderecoValido) {
            if (lblEndereco != null) lblEndereco.setText(endFormatado);
            if (lblListaEnderecos != null) lblListaEnderecos.setText("• " + endFormatado);
        } else {
            if (lblEndereco != null) lblEndereco.setText("Endereço não cadastrado");
            if (lblListaEnderecos != null) lblListaEnderecos.setText("• Localização não informada pelo centro de coleta.");
        }

        formatarEstatisticasDescarte(empresa.totalKgDescartado());
        formatarHorarios(empresa.horarios());
    }

    @FXML
    public void handleSelecionarEstrela1() {
        atualizarEstrelasFormulario(1);
    }

    @FXML
    public void handleSelecionarEstrela2() {
        atualizarEstrelasFormulario(2);
    }

    @FXML
    public void handleSelecionarEstrela3() {
        atualizarEstrelasFormulario(3);
    }

    @FXML
    public void handleSelecionarEstrela4() {
        atualizarEstrelasFormulario(4);
    }

    @FXML
    public void handleSelecionarEstrela5() {
        atualizarEstrelasFormulario(5);
    }

    private void atualizarEstrelasFormulario(int nota) {
        this.notaSelecionada = Math.max(0, Math.min(5, nota));
        Button[] botoes = {btnEstrela1, btnEstrela2, btnEstrela3, btnEstrela4, btnEstrela5};
        for (int i = 0; i < botoes.length; i++) {
            if (botoes[i] != null) {
                boolean ativa = this.notaSelecionada > 0 && (i + 1) <= this.notaSelecionada;
                botoes[i].setText(ativa ? "★" : "☆");
            }
        }
    }

    @FXML
    public void handleEnviarAvaliacao() {
        UsuarioResponse usuario = userSession != null ? userSession.getUsuarioLogado() : null;
        if (usuario == null || empresaAtual == null || empresaAtual.id() == null) {
            exibirStatusAvaliacao("Faça login como usuário para avaliar este centro.", true);
            return;
        }

        if (notaSelecionada < 1 || notaSelecionada > 5) {
            exibirStatusAvaliacao("Selecione de 1 a 5 estrelas antes de enviar.", true);
            return;
        }

        AvaliacaoService service = resolverAvaliacaoService();
        if (service == null) {
            exibirStatusAvaliacao("Serviço de avaliação indisponível no momento.", true);
            return;
        }

        String comentarioBruto = txtComentarioAvaliacao != null && txtComentarioAvaliacao.getText() != null
                ? txtComentarioAvaliacao.getText().trim()
                : "";
        String comentario = comentarioBruto.isEmpty() ? null : comentarioBruto;

        AvaliacaoCreateRequest request = new AvaliacaoCreateRequest(
                usuario.id(),
                notaSelecionada,
                comentario
        );

        try {
            service.registrarAvaliacao(empresaAtual.id(), request);
            if (txtComentarioAvaliacao != null) {
                txtComentarioAvaliacao.clear();
            }
            atualizarEstrelasFormulario(0);
            exibirStatusAvaliacao("Avaliação salva com sucesso!", false);
            carregarAvaliacoesEmpresa(empresaAtual.id());
        } catch (ResponseStatusException ex) {
            String motivo = ex.getReason() != null ? ex.getReason() : "Não foi possível registrar a avaliação.";
            exibirStatusAvaliacao(motivo, true);
        } catch (Exception ex) {
            exibirStatusAvaliacao("Erro ao enviar avaliação: " + ex.getMessage(), true);
        }
    }

    private AvaliacaoService resolverAvaliacaoService() {
        if (avaliacaoService != null) {
            return avaliacaoService;
        }
        if (applicationContext != null) {
            try {
                return applicationContext.getBean(AvaliacaoService.class);
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    private void exibirStatusAvaliacao(String mensagem, boolean erro) {
        if (lblStatusAvaliacao == null) return;
        lblStatusAvaliacao.setText(mensagem);
        lblStatusAvaliacao.setStyle(
                (erro ? "-fx-text-fill: #DC2626;" : "-fx-text-fill: #15803D;")
                + " -fx-font-size: 11px; -fx-font-weight: bold;"
        );
        lblStatusAvaliacao.setVisible(true);
        lblStatusAvaliacao.setManaged(true);
    }

    public void carregarAvaliacoesEmpresa(Long empresaId) {
        AvaliacaoService service = resolverAvaliacaoService();
        if (service == null || empresaId == null) {
            preencherResumoAvaliacoes(
                new ResumoAvaliacaoResponse(empresaId, 0.0, 0L, List.of())
            );
            return;
        }
        ResumoAvaliacaoResponse resumo = service.obterResumoAvaliacoes(empresaId);
        preencherResumoAvaliacoes(resumo);
    }

    public void preencherResumoAvaliacoes(ResumoAvaliacaoResponse resumo) {
        if (resumo == null || resumo.totalAvaliacoes() == 0) {
            if (lblNotaMedia != null) lblNotaMedia.setText("Sem nota");
            if (lblEstrelasNota != null) lblEstrelasNota.setText("☆☆☆☆☆");
            if (lblTotalAvaliacoes != null) lblTotalAvaliacoes.setText(
                "(0 avaliações)"
            );
            if (vboxComentariosAvaliacoes != null) {
                vboxComentariosAvaliacoes.getChildren().clear();
                Label vazio = new Label(
                    "Ainda não há avaliações registradas para este centro de coleta."
                );
                vazio.setStyle("-fx-text-fill: #64748B; -fx-font-size: 12px;");
                vazio.setWrapText(true);
                vboxComentariosAvaliacoes.getChildren().add(vazio);
            }
            return;
        }

        double media = resumo.mediaNota() != null ? resumo.mediaNota() : 0.0;
        if (lblNotaMedia != null) {
            lblNotaMedia.setText(String.format(Locale.US, "%.1f / 5.0", media));
        }
        if (lblEstrelasNota != null) {
            lblEstrelasNota.setText(gerarEstrelas((int) Math.round(media)));
        }
        if (lblTotalAvaliacoes != null) {
            String sufixo =
                resumo.totalAvaliacoes() == 1 ? "avaliação" : "avaliações";
            lblTotalAvaliacoes.setText(
                "(" + resumo.totalAvaliacoes() + " " + sufixo + ")"
            );
        }

        if (vboxComentariosAvaliacoes != null) {
            vboxComentariosAvaliacoes.getChildren().clear();
            List<AvaliacaoResponse> recentes =
                resumo.avaliacoes() != null
                    ? resumo.avaliacoes().stream().limit(3).toList()
                    : List.of();

            for (AvaliacaoResponse av : recentes) {
                String textoComentario =
                    av.comentario() != null && !av.comentario().isBlank()
                        ? "“" + av.comentario() + "”"
                        : "Avaliação sem comentário.";
                Label item = new Label(
                    gerarEstrelas(av.nota()) +
                        "  " +
                        av.nomeUsuario() +
                        ": " +
                        textoComentario
                );
                item.setStyle("-fx-text-fill: #475569; -fx-font-size: 12px;");
                item.setWrapText(true);
                vboxComentariosAvaliacoes.getChildren().add(item);
            }
        }
    }

    static String gerarEstrelas(int nota) {
        int estrelasCheias = Math.max(0, Math.min(5, nota));
        return "★".repeat(estrelasCheias) + "☆".repeat(5 - estrelasCheias);
    }

    private void formatarEstatisticasDescarte(BigDecimal totalKg) {
        if (lblStatToneladas == null) return;

        if (totalKg == null || totalKg.compareTo(BigDecimal.ZERO) == 0) {
            lblStatToneladas.setText("0 kg");
            if (lblStatToneladasDesc != null) {
                lblStatToneladasDesc.setText(
                    "de resíduo eletrônico destinados corretamente"
                );
            }
            return;
        }

        if (totalKg.compareTo(new BigDecimal("1000")) >= 0) {
            BigDecimal toneladas = totalKg.divide(
                new BigDecimal("1000"),
                1,
                RoundingMode.HALF_UP
            );
            lblStatToneladas.setText(
                toneladas.stripTrailingZeros().toPlainString() + " t"
            );
            if (lblStatToneladasDesc != null) {
                lblStatToneladasDesc.setText(
                    "de resíduo eletrônico recebidas e destinadas"
                );
            }
        } else {
            lblStatToneladas.setText(
                totalKg.stripTrailingZeros().toPlainString() + " kg"
            );
            if (lblStatToneladasDesc != null) {
                lblStatToneladasDesc.setText(
                    "de resíduo eletrônico destinados corretamente"
                );
            }
        }
    }

    private void formatarHorarios(List<HorarioFuncionamentoDTO> horarios) {
        if (horarios == null || horarios.isEmpty()) {
            return;
        }

        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("HH:mm");

        for (HorarioFuncionamentoDTO h : horarios) {
            String intervalo =
                h.abertura().format(dtf) + " às " + h.fechamento().format(dtf);

            if (
                h.diaSemana() == DayOfWeek.SATURDAY && lblHorarioSabado != null
            ) {
                lblHorarioSabado.setText(intervalo);
            } else if (
                h.diaSemana() == DayOfWeek.SUNDAY && lblHorarioDomingo != null
            ) {
                lblHorarioDomingo.setText(intervalo);
            } else if (
                lblHorarioSemana != null &&
                (h.diaSemana() == DayOfWeek.MONDAY ||
                    h.diaSemana() == DayOfWeek.FRIDAY)
            ) {
                lblHorarioSemana.setText(intervalo);
            }
        }
    }

    @FXML
    public void handleAbrirRegistroRecepcao() {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/RegistroRecepcao.fxml")
            );
            loader.setControllerFactory(applicationContext::getBean);
            Parent root = loader.load();

            boolean usuarioConectado = userSession != null && userSession.getUsuarioLogado() != null;
            Stage stage = (Stage) lblNomeEmpresa.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle(
                usuarioConectado
                    ? "Registro de Entrega de Resíduos - Gestão de Lixo Eletrônico"
                    : "Registro de Recepção de Resíduos - Gestão de Lixo Eletrônico"
            );
            stage.centerOnScreen();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void handleAbrirBalancoMassa() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/BalancoMassa.fxml"));
            loader.setControllerFactory(applicationContext::getBean);
            Parent root = loader.load();

            Stage stage = (Stage) lblNomeEmpresa.getScene().getWindow();
            stage.setScene(new Scene(root, 1050, 740));
            stage.setTitle("Balanço de Massa e Inventário - Gestão de Lixo Eletrônico");
            stage.centerOnScreen();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void handleSairOuVoltar() {
        boolean usuarioConectado = userSession != null && userSession.getUsuarioLogado() != null;

        if (usuarioConectado) {
            try {
                FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/PaginaInicial.fxml")
                );
                loader.setControllerFactory(applicationContext::getBean);
                Parent root = loader.load();

                PaginaInicialController paginaInicialController = loader.getController();
                paginaInicialController.setUsuarioLogado(userSession.getUsuarioLogado());

                Stage stage = (Stage) lblNomeEmpresa.getScene().getWindow();
                stage.setScene(new Scene(root, 1050, 700));
                stage.setTitle("Lugares Perto de Você - Gestão de Lixo Eletrônico");
                stage.centerOnScreen();
            } catch (IOException e) {
                e.printStackTrace();
            }
            return;
        }

        handleLogout();
    }

    @FXML
    public void handleLogout() {
        if (userSession != null) {
            userSession.logout();
        }
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/login.fxml")
            );
            loader.setControllerFactory(applicationContext::getBean);
            Parent root = loader.load();

            Stage stage = (Stage) lblNomeEmpresa.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Sistema de Gestão de Lixo Eletrônico");
            stage.centerOnScreen();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}