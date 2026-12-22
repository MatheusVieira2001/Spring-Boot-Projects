package com.microservico.matheus.dto;

import java.math.BigDecimal;

public record ProdutoCardapioResponse(
        Long id,
        String nome,
        String descricao,
        String categoria,
        BigDecimal preco,
        String imagemUrl) {
}
