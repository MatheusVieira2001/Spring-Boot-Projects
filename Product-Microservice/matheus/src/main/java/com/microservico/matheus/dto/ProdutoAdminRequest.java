package com.microservico.matheus.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProdutoAdminRequest(
        @NotBlank @Size(max = 120) String nome,
        @NotBlank @Size(max = 500) String descricao,
        @NotBlank @Size(max = 80) String categoria,
        @NotNull @DecimalMin("0.00") @DecimalMax("99999999.99") @Digits(integer = 8, fraction = 2) BigDecimal preco,
        @NotNull Boolean disponivel,
        @NotNull Integer ordemExibicao,
        boolean removerImagem) {
}
