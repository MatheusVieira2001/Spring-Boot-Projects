package com.microservico.matheus.controller;

import java.net.URI;
import java.util.List;

import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.microservico.matheus.dto.FormaPagamentoRequest;
import com.microservico.matheus.dto.FormaPagamentoResponse;
import com.microservico.matheus.service.FormaPagamentoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin/payment-methods")
@Validated
@Profile("admin")
public class FormaPagamentoAdminController {
    private final FormaPagamentoService service;

    public FormaPagamentoAdminController(FormaPagamentoService service) {
        this.service = service;
    }

    @GetMapping
    public List<FormaPagamentoResponse> listar() {
        return service.listarTodas();
    }

    @PostMapping
    public ResponseEntity<FormaPagamentoResponse> criar(@Valid @RequestBody FormaPagamentoRequest request) {
        FormaPagamentoResponse created = service.criar(request);
        return ResponseEntity.created(URI.create("/api/admin/payment-methods/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    public FormaPagamentoResponse atualizar(
            @PathVariable Long id,
            @Valid @RequestBody FormaPagamentoRequest request) {
        return service.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        service.remover(id);
        return ResponseEntity.noContent().build();
    }
}
