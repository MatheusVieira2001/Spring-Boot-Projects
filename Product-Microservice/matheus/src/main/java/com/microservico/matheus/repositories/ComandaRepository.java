package com.microservico.matheus.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.microservico.matheus.model.Comanda;
import com.microservico.matheus.model.StatusComanda;

import jakarta.persistence.LockModeType;

public interface ComandaRepository extends JpaRepository<Comanda, Long> {
    Optional<Comanda> findByMesaIdAndStatus(Long mesaId, StatusComanda status);

    List<Comanda> findAllByStatusOrderByAbertaEmDesc(StatusComanda status);

    boolean existsByFormaPagamentoId(Long formaPagamentoId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select comanda from Comanda comanda where comanda.id = :id")
    Optional<Comanda> findForUpdate(@Param("id") Long id);
}
