package com.microservico.matheus.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.context.annotation.Profile;

import com.microservico.matheus.dto.CriarPedidoRequest;
import com.microservico.matheus.dto.PedidoCriadoResponse;
import com.microservico.matheus.dto.StatusPedidoResponse;
import com.microservico.matheus.service.PedidoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/orders")
@Validated
@Profile("storefront")
public class PedidoController {
    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @PostMapping
    public ResponseEntity<PedidoCriadoResponse> criar(@Valid @RequestBody CriarPedidoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pedidoService.criar(request));
    }

    @GetMapping("/{id}/status")
    public StatusPedidoResponse consultarStatus(@PathVariable Long id) {
        return pedidoService.consultarStatus(id);
    }
}
