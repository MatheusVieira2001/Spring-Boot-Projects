package com.microservico.matheus.dto;

import java.util.Set;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AtualizarAcessoUsuarioRequest(
        @NotNull Boolean ativo,
        @NotNull Set<String> permissoes,
        @Size(min = 12, max = 72) String senha) {
}
