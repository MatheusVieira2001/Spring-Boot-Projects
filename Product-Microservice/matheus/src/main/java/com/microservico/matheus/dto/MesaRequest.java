package com.microservico.matheus.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record MesaRequest(
        @NotNull @Min(1) @Max(999) Integer numero,
        @NotBlank @Size(max = 60) String nome,
        @NotNull Boolean ativa) {
}
