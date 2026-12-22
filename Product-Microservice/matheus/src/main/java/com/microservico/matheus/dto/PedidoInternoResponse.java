package com.microservico.matheus.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.microservico.matheus.model.StatusPedido;
import com.microservico.matheus.model.TipoEntrega;

public record PedidoInternoResponse(
        Long id,
        TipoEntrega tipoEntrega,
        String comandaCodigo,
        Integer mesaNumero,
        String mesaNome,
        String cliente,
        StatusPedido status,
        LocalDateTime criadoEm,
        String observacoes,
        BigDecimal total,
        List<ItemResponse> itens) {

    public record ItemResponse(String nomeProduto, int quantidade, BigDecimal subtotal) {
    }
}
