package com.microservico.matheus.dto;

public record FormaPagamentoResponse(
        Long id,
        String nome,
        boolean ativa,
        int ordemExibicao) {
}
