package com.microservico.matheus.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.microservico.matheus.model.Categoria;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    Optional<Categoria> findByNomeIgnoreCase(String nome);
    boolean existsByNomeIgnoreCase(String nome);
    List<Categoria> findAllByOrderByOrdemExibicaoAscNomeAsc();
    List<Categoria> findAllByAtivaTrueOrderByOrdemExibicaoAscNomeAsc();
}
