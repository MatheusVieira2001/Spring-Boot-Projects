package com.microservico.matheus.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

public record CriarPedidoComandaRequest(
        @NotEmpty List<@Valid ItemPedidoRequest> itens,
        @Size(max = 500) String observacoes) {
}
