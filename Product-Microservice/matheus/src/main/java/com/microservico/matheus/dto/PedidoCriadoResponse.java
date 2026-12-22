package com.microservico.matheus.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.microservico.matheus.model.StatusPedido;

public record PedidoCriadoResponse(
        Long id,
        StatusPedido status,
        BigDecimal total,
        LocalDateTime criadoEm) {
}
