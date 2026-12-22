package com.microservico.matheus.controller;

import java.util.List;

import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.microservico.matheus.dto.MesaRequest;
import com.microservico.matheus.dto.MesaResponse;
import com.microservico.matheus.service.OperacaoSalaoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin/tables")
@Profile("admin")
public class MesaAdminController {
    private final OperacaoSalaoService operacaoService;

    public MesaAdminController(OperacaoSalaoService operacaoService) {
        this.operacaoService = operacaoService;
    }

    @GetMapping
    public List<MesaResponse> listarMesas() {
        return operacaoService.listarMesas();
    }

    @PostMapping
    public ResponseEntity<MesaResponse> criarMesa(@Valid @RequestBody MesaRequest request) {
        return ResponseEntity.status(201).body(operacaoService.criarMesa(request));
    }

    @PutMapping("/{id}")
    public MesaResponse atualizarMesa(@PathVariable Long id, @Valid @RequestBody MesaRequest request) {
        return operacaoService.atualizarMesa(id, request);
    }
}
