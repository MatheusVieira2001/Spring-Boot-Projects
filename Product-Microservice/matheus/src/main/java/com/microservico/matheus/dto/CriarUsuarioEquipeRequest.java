package com.microservico.matheus.dto;

import java.util.Set;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CriarUsuarioEquipeRequest(
        @NotBlank @Size(max = 80) String usuario,
        @NotBlank @Size(min = 12, max = 72) String senha,
        @NotNull Set<@NotBlank @Size(max = 40) String> permissoes) {
}
