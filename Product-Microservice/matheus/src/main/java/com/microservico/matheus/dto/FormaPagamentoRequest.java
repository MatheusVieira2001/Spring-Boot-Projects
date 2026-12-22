package com.microservico.matheus.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record FormaPagamentoRequest(
        @NotBlank @Size(max = 80) String nome,
        @NotNull Boolean ativa,
        @Min(0) @Max(999) int ordemExibicao) {
}
