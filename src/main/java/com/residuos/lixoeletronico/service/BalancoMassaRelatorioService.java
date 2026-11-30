package com.residuos.lixoeletronico.service;

import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.residuos.lixoeletronico.controller.RegistroRecepcaoController;
import com.residuos.lixoeletronico.dto.balanco.BalancoMassaResponse;
import com.residuos.lixoeletronico.dto.balanco.ItemInventarioCategoriaDTO;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Service
public class BalancoMassaRelatorioService {

    private static final Color AZUL_ESCURO = new Color(11, 27, 79);
    private static final Color VERDE_PRINCIPAL = new Color(46, 125, 50);
    private static final Color CINZA_CLARO = new Color(248, 250, 252);
    private static final Color BORDA_SUAVE = new Color(226, 232, 240);
    private static final Color TEXTO_SECUNDARIO = new Color(100, 116, 139);

    private static final DateTimeFormatter FMT_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FMT_DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm");

    public byte[] gerarRelatorioPdf(BalancoMassaResponse balanco) {
        if (balanco == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Dados do balanço de massa são obrigatórios.");
        }

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4, 36, 36, 40, 40);
            PdfWriter.getInstance(document, out);
            document.open();

            Font fonteSubtitulo = new Font(Font.HELVETICA, 9, Font.BOLD, VERDE_PRINCIPAL);
            Font fonteTitulo = new Font(Font.HELVETICA, 18, Font.BOLD, AZUL_ESCURO);
            Font fonteMeta = new Font(Font.HELVETICA, 10, Font.NORMAL, TEXTO_SECUNDARIO);
            Font fonteSecao = new Font(Font.HELVETICA, 12, Font.BOLD, AZUL_ESCURO);
            Font fonteCabecalhoTabela = new Font(Font.HELVETICA, 9, Font.BOLD, Color.WHITE);
            Font fonteCelula = new Font(Font.HELVETICA, 9, Font.NORMAL, Color.DARK_GRAY);
            Font fonteCelulaNegrito = new Font(Font.HELVETICA, 9, Font.BOLD, AZUL_ESCURO);

            // Cabeçalho
            Paragraph sub = new Paragraph("AUDITORIA E CONTROLE DE INVENTÁRIO DE SUCATAS", fonteSubtitulo);
            sub.setSpacingAfter(2);
            document.add(sub);

            Paragraph titulo = new Paragraph("Relatório de Balanço de Massa", fonteTitulo);
            titulo.setSpacingAfter(4);
            document.add(titulo);

            String periodoTexto = formatarPeriodo(balanco.dataInicio(), balanco.dataFim());
            Paragraph meta = new Paragraph(
                "Empresa: " + balanco.nomeEmpresa()
                + "   |   Período: " + periodoTexto
                + "\nEmitido em: " + LocalDateTime.now().format(FMT_DATA_HORA),
                fonteMeta
            );
            meta.setSpacingAfter(16);
            document.add(meta);

            // Resumo Consolidado (KPIs)
            Paragraph secResumo = new Paragraph("1. Resumo Consolidado de Massa", fonteSecao);
            secResumo.setSpacingAfter(8);
            document.add(secResumo);

            PdfPTable tabelaKpis = new PdfPTable(5);
            tabelaKpis.setWidthPercentage(100);
            tabelaKpis.setSpacingAfter(14);

            adicionarCardKpi(tabelaKpis, "ENTRADAS TOTAIS", formatarKg(balanco.totalEntradasKg()) + " kg");
            adicionarCardKpi(tabelaKpis, "SAÍDAS (DESTINADO)", formatarKg(balanco.totalDestinadoKg()) + " kg");
            adicionarCardKpi(tabelaKpis, "INVENTÁRIO ATUAL", formatarKg(balanco.totalInventarioAtualKg()) + " kg");
            adicionarCardKpi(tabelaKpis, "PERDAS / REJEITOS", formatarKg(balanco.totalPerdasKg()) + " kg");
            adicionarCardKpi(tabelaKpis, "APROVEITAMENTO",
                String.format(Locale.US, "%.2f%%", balanco.taxaAproveitamentoPercentual()));

            document.add(tabelaKpis);

            // Status da Equação de Auditoria
            boolean fechado = balanco.diferencaAuditoriaKg().compareTo(BigDecimal.ZERO) == 0;
            Color corAuditoria = fechado ? VERDE_PRINCIPAL : new Color(220, 38, 38);
            Font fonteAuditoria = new Font(Font.HELVETICA, 10, Font.BOLD, corAuditoria);
            String textoAuditoria = (fechado ? "Status da Auditoria: Equação fechada (Diferença: "
                : "Status da Auditoria: Divergência detectada (Diferença: ")
                + formatarKg(balanco.diferencaAuditoriaKg()) + " kg)";

            Paragraph pAuditoria = new Paragraph(textoAuditoria, fonteAuditoria);
            pAuditoria.setSpacingAfter(16);
            document.add(pAuditoria);

            // Tabela Detalhada por Categoria
            Paragraph secTabela = new Paragraph("2. Inventário Detalhado por Categoria de Material", fonteSecao);
            secTabela.setSpacingAfter(8);
            document.add(secTabela);

            PdfPTable tabelaCategorias = new PdfPTable(new float[]{2.4f, 1.1f, 1.1f, 1.3f, 1.1f, 1.1f, 1.0f});
            tabelaCategorias.setWidthPercentage(100);

            String[] colunas = {
                "Categoria", "Entradas (kg)", "Estoque (kg)",
                "Processam. (kg)", "Saldo Atual (kg)", "Destinado (kg)", "Perdas (kg)"
            };
            for (String col : colunas) {
                PdfPCell cell = new PdfPCell(new Phrase(col, fonteCabecalhoTabela));
                cell.setBackgroundColor(AZUL_ESCURO);
                cell.setPadding(6);
                cell.setBorderColor(AZUL_ESCURO);
                cell.setHorizontalAlignment(col.equals("Categoria") ? Element.ALIGN_LEFT : Element.ALIGN_RIGHT);
                tabelaCategorias.addCell(cell);
            }

            if (balanco.itensPorCategoria() == null || balanco.itensPorCategoria().isEmpty()) {
                PdfPCell vazio = new PdfPCell(new Phrase("Nenhuma movimentação registrada no período selecionado.", fonteCelula));
                vazio.setColspan(7);
                vazio.setPadding(10);
                vazio.setHorizontalAlignment(Element.ALIGN_CENTER);
                vazio.setBorderColor(BORDA_SUAVE);
                tabelaCategorias.addCell(vazio);
            } else {
                boolean alternar = false;
                for (ItemInventarioCategoriaDTO item : balanco.itensPorCategoria()) {
                    Color fundo = alternar ? CINZA_CLARO : Color.WHITE;
                    alternar = !alternar;

                    String nomeCategoria = RegistroRecepcaoController.formatarCategoria(item.categoria());
                    adicionarCelulaDado(tabelaCategorias, nomeCategoria, fonteCelulaNegrito, fundo, Element.ALIGN_LEFT);
                    adicionarCelulaDado(tabelaCategorias, formatarKg(item.entradasKg()), fonteCelula, fundo, Element.ALIGN_RIGHT);
                    adicionarCelulaDado(tabelaCategorias, formatarKg(item.emEstoqueKg()), fonteCelula, fundo, Element.ALIGN_RIGHT);
                    adicionarCelulaDado(tabelaCategorias, formatarKg(item.emProcessamentoKg()), fonteCelula, fundo, Element.ALIGN_RIGHT);
                    adicionarCelulaDado(tabelaCategorias, formatarKg(item.inventarioAtualKg()), fonteCelulaNegrito, fundo, Element.ALIGN_RIGHT);
                    adicionarCelulaDado(tabelaCategorias, formatarKg(item.destinadoKg()), fonteCelula, fundo, Element.ALIGN_RIGHT);
                    adicionarCelulaDado(tabelaCategorias, formatarKg(item.perdasKg()), fonteCelula, fundo, Element.ALIGN_RIGHT);
                }
            }

            document.add(tabelaCategorias);

            // Rodapé explicativo
            Paragraph rodape = new Paragraph(
                "\nFórmula de Auditoria: Entradas Totais = Saídas Destinadas + Inventário Atual (Em Estoque + Em Processamento) + Perdas.",
                fonteMeta
            );
            document.add(rodape);

            document.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new ResponseStatusException(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Falha ao gerar o relatório PDF: " + e.getMessage(),
                e
            );
        }
    }

    private void adicionarCardKpi(PdfPTable table, String titulo, String valor) {
        Font fTitulo = new Font(Font.HELVETICA, 7, Font.BOLD, TEXTO_SECUNDARIO);
        Font fValor = new Font(Font.HELVETICA, 11, Font.BOLD, AZUL_ESCURO);

        Paragraph p = new Paragraph();
        p.add(new Chunk(titulo + "\n", fTitulo));
        p.add(new Chunk(valor, fValor));

        PdfPCell cell = new PdfPCell(p);
        cell.setBackgroundColor(CINZA_CLARO);
        cell.setBorderColor(BORDA_SUAVE);
        cell.setPadding(8);
        table.addCell(cell);
    }

    private void adicionarCelulaDado(PdfPTable table, String texto, Font fonte, Color fundo, int alinhamento) {
        PdfPCell cell = new PdfPCell(new Phrase(texto, fonte));
        cell.setBackgroundColor(fundo);
        cell.setBorderColor(BORDA_SUAVE);
        cell.setPadding(6);
        cell.setHorizontalAlignment(alinhamento);
        table.addCell(cell);
    }

    private String formatarKg(BigDecimal valor) {
        BigDecimal v = valor != null ? valor : BigDecimal.ZERO;
        return String.format(Locale.US, "%.2f", v);
    }

    private String formatarPeriodo(LocalDate inicio, LocalDate fim) {
        if (inicio == null && fim == null) return "Todo o histórico";
        if (inicio != null && fim != null) return inicio.format(FMT_DATA) + " a " + fim.format(FMT_DATA);
        if (inicio != null) return "A partir de " + inicio.format(FMT_DATA);
        return "Até " + fim.format(FMT_DATA);
    }
}