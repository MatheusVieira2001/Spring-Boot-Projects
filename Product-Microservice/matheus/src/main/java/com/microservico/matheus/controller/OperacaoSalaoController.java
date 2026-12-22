package com.microservico.matheus.controller;

import java.util.List;

import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.microservico.matheus.dto.AbrirComandaRequest;
import com.microservico.matheus.dto.AtualizarStatusCozinhaRequest;
import com.microservico.matheus.dto.ComandaResponse;
import com.microservico.matheus.dto.CriarPedidoComandaRequest;
import com.microservico.matheus.dto.FecharComandaRequest;
import com.microservico.matheus.dto.FormaPagamentoResponse;
import com.microservico.matheus.dto.MesaResponse;
import com.microservico.matheus.dto.PedidoInternoResponse;
import com.microservico.matheus.service.FormaPagamentoService;
import com.microservico.matheus.service.OperacaoSalaoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/internal")
@Validated
@Profile("internal")
public class OperacaoSalaoController {
    private final OperacaoSalaoService operacaoService;
    private final FormaPagamentoService formaPagamentoService;

    public OperacaoSalaoController(
            OperacaoSalaoService operacaoService,
            FormaPagamentoService formaPagamentoService) {
        this.operacaoService = operacaoService;
        this.formaPagamentoService = formaPagamentoService;
    }

    @GetMapping("/tables")
    public List<MesaResponse> listarMesas() {
        return operacaoService.listarMesasAtivas();
    }

    @GetMapping("/commands")
    public List<ComandaResponse> listarComandas() {
        return operacaoService.listarComandasAbertas();
    }

    @PostMapping("/commands")
    public ResponseEntity<ComandaResponse> abrirComanda(@Valid @RequestBody AbrirComandaRequest request) {
        return ResponseEntity.status(201).body(operacaoService.abrirComanda(request));
    }

    @PostMapping("/commands/{id}/orders")
    public ComandaResponse adicionarPedido(
            @PathVariable Long id,
            @Valid @RequestBody CriarPedidoComandaRequest request) {
        return operacaoService.adicionarPedido(id, request);
    }

    @PostMapping("/commands/{id}/close")
    public ComandaResponse fecharComanda(
            @PathVariable Long id,
            @Valid @RequestBody FecharComandaRequest request) {
        return operacaoService.fecharComanda(id, request.formaPagamentoId());
    }

    @GetMapping("/kitchen/orders")
    public List<PedidoInternoResponse> listarCozinha() {
        return operacaoService.listarCozinha();
    }

    @PatchMapping("/kitchen/orders/{id}/status")
    public PedidoInternoResponse atualizarStatusCozinha(
            @PathVariable Long id,
            @Valid @RequestBody AtualizarStatusCozinhaRequest request) {
        return operacaoService.atualizarStatusCozinha(id, request.status());
    }

    @GetMapping("/payment-methods")
    public List<FormaPagamentoResponse> listarMeiosPagamentoAtivos() {
        return formaPagamentoService.listarAtivas();
    }
}
