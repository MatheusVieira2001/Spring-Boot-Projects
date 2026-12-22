package com.microservico.matheus.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SiteProfileRequest(
        @NotBlank @Size(max = 60) String nomeProduto,
        @NotBlank @Size(max = 100) String slogan,
        @NotBlank @Size(max = 120) String tituloDestaque,
        @NotBlank @Size(max = 350) String textoDestaque,
        @NotBlank @Size(max = 120) String tituloSobre,
        @NotBlank @Size(max = 350) String textoSobre) {
}
