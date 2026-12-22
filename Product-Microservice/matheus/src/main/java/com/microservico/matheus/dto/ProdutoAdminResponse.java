package com.microservico.matheus.dto;

import java.math.BigDecimal;

public record ProdutoAdminResponse(
        Long id,
        String nome,
        String descricao,
        String categoria,
        BigDecimal preco,
        String imagemUrl,
        boolean disponivel,
        int ordemExibicao) {
}
