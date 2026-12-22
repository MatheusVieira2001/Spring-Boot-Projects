package com.microservico.matheus.dto;

import com.microservico.matheus.model.StatusPedido;

import jakarta.validation.constraints.NotNull;

public record AtualizarStatusCozinhaRequest(@NotNull StatusPedido status) {
}
