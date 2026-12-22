package com.microservico.matheus.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.microservico.matheus.model.StatusComanda;

public record ComandaResponse(
        Long id,
        String codigo,
        int mesaNumero,
        String mesaNome,
        StatusComanda status,
        LocalDateTime abertaEm,
        LocalDateTime fechadaEm,
        BigDecimal total,
        String formaPagamentoNome,
        List<PedidoInternoResponse> pedidos) {
}
