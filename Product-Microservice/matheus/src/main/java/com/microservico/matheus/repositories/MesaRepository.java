package com.microservico.matheus.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.microservico.matheus.model.Mesa;

import jakarta.persistence.LockModeType;

public interface MesaRepository extends JpaRepository<Mesa, Long> {
    boolean existsByNumero(int numero);

    boolean existsByNumeroAndIdNot(int numero, Long id);

    List<Mesa> findAllByOrderByNumeroAsc();

    List<Mesa> findAllByAtivaTrueOrderByNumeroAsc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select mesa from Mesa mesa where mesa.id = :id")
    java.util.Optional<Mesa> findForUpdate(@Param("id") Long id);
}
