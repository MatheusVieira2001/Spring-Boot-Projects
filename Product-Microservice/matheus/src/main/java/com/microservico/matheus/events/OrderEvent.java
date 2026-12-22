package com.microservico.matheus.events;

import java.time.LocalDateTime;

import com.microservico.matheus.model.Pedido;
import com.microservico.matheus.model.StatusPedido;
import com.microservico.matheus.model.TipoEntrega;

public record OrderEvent(
        String eventType,
        Long orderId,
        StatusPedido status,
        TipoEntrega tipoEntrega,
        String comandaCodigo,
        Integer mesaNumero,
        String mesaNome,
        String cliente,
        LocalDateTime ocorridoEm) {

    public static OrderEvent created(Pedido pedido) {
        return from("ORDER_CREATED", pedido);
    }

    public static OrderEvent statusChanged(Pedido pedido) {
        return from("ORDER_STATUS_CHANGED", pedido);
    }

    private static OrderEvent from(String eventType, Pedido pedido) {
        var comanda = pedido.getComanda();
        return new OrderEvent(
                eventType,
                pedido.getId(),
                pedido.getStatus(),
                pedido.getTipoEntrega(),
                comanda == null ? null : comanda.getCodigo(),
                comanda == null ? null : comanda.getMesa().getNumero(),
                comanda == null ? null : comanda.getMesa().getNome(),
                comanda == null ? pedido.getNomeCliente() : null,
                LocalDateTime.now());
    }
}
