package com.microservico.matheus.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.microservico.matheus.model.FormaPagamento;

public interface FormaPagamentoRepository extends JpaRepository<FormaPagamento, Long> {
    List<FormaPagamento> findAllByOrderByOrdemExibicaoAscNomeAsc();

    List<FormaPagamento> findAllByAtivaTrueOrderByOrdemExibicaoAscNomeAsc();

    boolean existsByNomeIgnoreCase(String nome);

    boolean existsByNomeIgnoreCaseAndIdNot(String nome, Long id);
}
