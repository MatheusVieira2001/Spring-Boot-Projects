package com.microservico.matheus.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ItemPedidoRequest(
        @NotNull Long produtoId,
        @Min(1) @Max(20) int quantidade) {
}
