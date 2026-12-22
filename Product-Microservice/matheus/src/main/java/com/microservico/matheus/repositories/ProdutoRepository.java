package com.microservico.matheus.repositories;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import com.microservico.matheus.model.Produto;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {
    boolean existsByNomeIgnoreCase(String nome);
    boolean existsByNomeIgnoreCaseAndIdNot(String nome, Long id);
    boolean existsByCategoriaIgnoreCase(String categoria);
    long countByCategoriaIgnoreCase(String categoria);
    List<Produto> findAllByDisponivelTrue(Sort sort);
    List<Produto> findAllByCategoriaIgnoreCase(String categoria);
}
