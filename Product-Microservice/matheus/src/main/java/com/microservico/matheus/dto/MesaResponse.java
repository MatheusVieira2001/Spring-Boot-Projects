package com.microservico.matheus.dto;

import java.math.BigDecimal;

public record MesaResponse(
        Long id,
        int numero,
        String nome,
        boolean ativa,
        Long comandaAbertaId,
        String codigoComanda,
        BigDecimal totalComanda) {
}
