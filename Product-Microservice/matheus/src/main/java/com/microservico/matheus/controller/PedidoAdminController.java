package com.microservico.matheus.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.context.annotation.Profile;

import com.microservico.matheus.dto.AtualizarStatusRequest;
import com.microservico.matheus.dto.PedidoAdminResponse;
import com.microservico.matheus.service.PedidoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin/orders")
@Profile("admin")
public class PedidoAdminController {
    private final PedidoService pedidoService;

    public PedidoAdminController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @GetMapping
    public List<PedidoAdminResponse> listar() {
        return pedidoService.listar();
    }

    @PatchMapping("/{id}/status")
    public PedidoAdminResponse atualizarStatus(
            @PathVariable Long id,
            @Valid @RequestBody AtualizarStatusRequest request) {
        return pedidoService.atualizarStatus(id, request.status());
    }
}
