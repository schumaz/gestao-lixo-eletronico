package com.residuos.lixoeletronico.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.residuos.lixoeletronico.dto.empresa.BuscaEmpresasResponse;
import com.residuos.lixoeletronico.dto.empresa.EmpresaCreateRequest;
import com.residuos.lixoeletronico.dto.empresa.EmpresaProximaResponse;
import com.residuos.lixoeletronico.dto.empresa.EmpresaResponse;
import com.residuos.lixoeletronico.model.Empresa;
import com.residuos.lixoeletronico.service.EmpresaService;

@RestController
@RequestMapping("/api/empresas")
public class EmpresaController {

    private final EmpresaService empresaService;

    public EmpresaController(EmpresaService empresaService) {
        this.empresaService = empresaService;
    }

    @PostMapping
    public ResponseEntity<EmpresaResponse> criarEmpresa(@RequestBody EmpresaCreateRequest request) {
        EmpresaResponse criada = empresaService.criarEmpresa(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(criada);
    }

    @GetMapping("/{id}/perfil")
    public ResponseEntity<EmpresaResponse> buscarPerfil(@PathVariable Long id) {
        return ResponseEntity.ok(empresaService.buscarPerfilPorId(id));
    }

    @GetMapping
    public ResponseEntity<List<EmpresaProximaResponse>> listarTodas(
            @RequestParam(required = false) Long usuarioId,
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) String endereco
    ) {
        return ResponseEntity.ok(
                empresaService.filtrarEOrdenarEmpresas(usuarioId, nome, endereco)
        );
    }

    @GetMapping("/proximas")
    public ResponseEntity<List<EmpresaProximaResponse>> buscarProximasPorEndereco(
            @RequestParam(required = false) Long usuarioId,
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) String endereco
    ) {
        return ResponseEntity.ok(
                empresaService.filtrarEOrdenarEmpresas(usuarioId, nome, endereco)
        );
    }

    @GetMapping("/busca")
    public ResponseEntity<BuscaEmpresasResponse> buscarComStatusLocalizacao(
            @RequestParam(required = false) Long usuarioId,
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) String endereco
    ) {
        return ResponseEntity.ok(
                empresaService.buscarEmpresasComStatus(usuarioId, nome, endereco)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<Empresa> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(empresaService.buscarEntidadePorId(id));
    }
}