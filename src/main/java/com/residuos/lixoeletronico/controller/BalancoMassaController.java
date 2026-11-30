package com.residuos.lixoeletronico.controller;

import com.residuos.lixoeletronico.dto.balanco.BalancoMassaResponse;
import com.residuos.lixoeletronico.service.BalancoMassaRelatorioService;
import com.residuos.lixoeletronico.service.BalancoMassaService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/empresas/{empresaId}/balanco-massa")
public class BalancoMassaController {

    private final BalancoMassaService balancoMassaService;
    private final BalancoMassaRelatorioService balancoMassaRelatorioService;

    public BalancoMassaController(
        BalancoMassaService balancoMassaService,
        BalancoMassaRelatorioService balancoMassaRelatorioService
    ) {
        this.balancoMassaService = balancoMassaService;
        this.balancoMassaRelatorioService = balancoMassaRelatorioService;
    }

    @GetMapping
    public ResponseEntity<BalancoMassaResponse> consultarBalancoMassa(
        @PathVariable Long empresaId,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim
    ) {
        return ResponseEntity.ok(
            balancoMassaService.calcularBalancoMassa(empresaId, dataInicio, dataFim)
        );
    }

    @GetMapping(value = "/exportar/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> exportarBalancoMassaPdf(
        @PathVariable Long empresaId,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim
    ) {
        BalancoMassaResponse balanco = balancoMassaService.calcularBalancoMassa(empresaId, dataInicio, dataFim);
        byte[] pdfBytes = balancoMassaRelatorioService.gerarRelatorioPdf(balanco);

        String nomeArquivo = "balanco-massa-empresa-" + empresaId + ".pdf";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment().filename(nomeArquivo).build());

        return ResponseEntity.ok()
            .headers(headers)
            .body(pdfBytes);
    }
}