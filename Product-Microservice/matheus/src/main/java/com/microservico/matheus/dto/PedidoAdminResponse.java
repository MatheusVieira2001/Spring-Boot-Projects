package com.microservico.matheus.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.microservico.matheus.model.StatusPedido;
import com.microservico.matheus.model.TipoEntrega;

public record PedidoAdminResponse(
        Long id,
        String nomeCliente,
        String telefone,
        TipoEntrega tipoEntrega,
        String endereco,
        String observacoes,
        StatusPedido status,
        BigDecimal total,
        LocalDateTime criadoEm,
        List<ItemResponse> itens) {

    public record ItemResponse(String nomeProduto, int quantidade, BigDecimal subtotal) {
    }
}
