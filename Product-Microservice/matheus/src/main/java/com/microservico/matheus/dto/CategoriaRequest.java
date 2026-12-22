package com.microservico.matheus.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CategoriaRequest(
        @NotBlank @Size(max = 80) String nome,
        @Size(max = 250) String descricao,
        @NotNull Integer ordemExibicao,
        @NotNull Boolean ativa) {
}
