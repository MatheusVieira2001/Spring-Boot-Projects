package com.microservico.matheus.dto;

import java.util.List;

import com.microservico.matheus.model.TipoEntrega;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CriarPedidoRequest(
        @NotBlank @Size(max = 100) String nomeCliente,
        @NotBlank @Size(max = 30) String telefone,
        @NotNull TipoEntrega tipoEntrega,
        @Size(max = 250) String endereco,
        @Size(max = 500) String observacoes,
        @NotEmpty List<@Valid ItemPedidoRequest> itens) {
}
