package com.microservico.matheus.dto;

import jakarta.validation.constraints.NotNull;

public record AbrirComandaRequest(@NotNull Long mesaId) {
}
