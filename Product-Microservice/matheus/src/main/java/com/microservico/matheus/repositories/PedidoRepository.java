package com.microservico.matheus.repositories;

import java.util.List;
import java.util.Collection;

import org.springframework.data.jpa.repository.JpaRepository;

import com.microservico.matheus.model.Pedido;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    List<Pedido> findAllByOrderByCriadoEmDesc();

    List<Pedido> findAllByTipoEntregaNotOrderByCriadoEmDesc(
            com.microservico.matheus.model.TipoEntrega tipoEntrega);

    List<Pedido> findAllByComandaIdOrderByCriadoEmAsc(Long comandaId);

    List<Pedido> findAllByTipoEntregaAndStatusInOrderByCriadoEmAsc(
            com.microservico.matheus.model.TipoEntrega tipoEntrega,
            Collection<com.microservico.matheus.model.StatusPedido> status);

    List<Pedido> findAllByStatusInOrderByCriadoEmAsc(
            Collection<com.microservico.matheus.model.StatusPedido> status);
}
