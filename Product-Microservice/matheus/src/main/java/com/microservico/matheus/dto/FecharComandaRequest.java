package com.microservico.matheus.dto;

import jakarta.validation.constraints.NotNull;

public record FecharComandaRequest(@NotNull Long formaPagamentoId) {
}
