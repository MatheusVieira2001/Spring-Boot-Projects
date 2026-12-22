package com.microservico.matheus.dto;

public record CategoriaResponse(
        Long id,
        String nome,
        String descricao,
        int ordemExibicao,
        boolean ativa,
        long produtosVinculados) {
}
