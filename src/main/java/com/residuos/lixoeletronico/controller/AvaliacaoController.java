package com.residuos.lixoeletronico.controller;

import com.residuos.lixoeletronico.dto.avaliacao.AvaliacaoCreateRequest;
import com.residuos.lixoeletronico.dto.avaliacao.AvaliacaoResponse;
import com.residuos.lixoeletronico.dto.avaliacao.CentroAvaliavelResponse;
import com.residuos.lixoeletronico.dto.avaliacao.ResumoAvaliacaoResponse;
import com.residuos.lixoeletronico.service.AvaliacaoService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class AvaliacaoController {

    private final AvaliacaoService service;

    public AvaliacaoController(AvaliacaoService service) {
        this.service = service;
    }

    @PostMapping("/empresas/{empresaId}/avaliacoes")
    public ResponseEntity<AvaliacaoResponse> registrarAvaliacao(
        @PathVariable Long empresaId,
        @RequestBody @Valid AvaliacaoCreateRequest request
    ) {
        AvaliacaoResponse response = service.registrarAvaliacao(
            empresaId,
            request
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/empresas/{empresaId}/avaliacoes")
    public ResponseEntity<ResumoAvaliacaoResponse> consultarAvaliacoes(
        @PathVariable Long empresaId
    ) {
        return ResponseEntity.ok(service.obterResumoAvaliacoes(empresaId));
    }

    @GetMapping("/usuarios/{usuarioId}/centros-avaliaveis")
    public ResponseEntity<
        List<CentroAvaliavelResponse>
    > listarCentrosAvaliaveis(@PathVariable Long usuarioId) {
        return ResponseEntity.ok(
            service.listarCentrosAvaliaveisPorUsuario(usuarioId)
        );
    }
}
