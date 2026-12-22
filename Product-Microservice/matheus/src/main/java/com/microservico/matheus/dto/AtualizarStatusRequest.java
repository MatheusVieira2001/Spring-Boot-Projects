package com.microservico.matheus.dto;

import com.microservico.matheus.model.StatusPedido;

import jakarta.validation.constraints.NotNull;

public record AtualizarStatusRequest(@NotNull StatusPedido status) {
}
