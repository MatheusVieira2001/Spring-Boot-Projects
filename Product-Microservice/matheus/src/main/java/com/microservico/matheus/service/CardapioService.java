package com.microservico.matheus.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.microservico.matheus.dto.ProdutoCardapioResponse;
import com.microservico.matheus.repositories.CategoriaRepository;
import com.microservico.matheus.repositories.ProdutoRepository;

@Service
public class CardapioService {
    private final ProdutoRepository produtoRepository;
    private final CategoriaRepository categoriaRepository;

    public CardapioService(ProdutoRepository produtoRepository, CategoriaRepository categoriaRepository) {
        this.produtoRepository = produtoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "catalog", key = "'all'")
    public List<ProdutoCardapioResponse> listar() {
        Map<String, Integer> categoriasAtivas = categoriaRepository.findAllByAtivaTrueOrderByOrdemExibicaoAscNomeAsc()
                .stream()
                .collect(Collectors.toMap(
                        categoria -> categoria.getNome().toLowerCase(Locale.ROOT),
                        categoria -> categoria.getOrdemExibicao()));
        return produtoRepository.findAllByDisponivelTrue(Sort.unsorted())
                .stream()
                .filter(produto -> categoriasAtivas.containsKey(produto.getCategoria().toLowerCase(Locale.ROOT)))
                .sorted(java.util.Comparator
                        .comparingInt((com.microservico.matheus.model.Produto produto) ->
                                categoriasAtivas.get(produto.getCategoria().toLowerCase(Locale.ROOT)))
                        .thenComparingInt(com.microservico.matheus.model.Produto::getOrdemExibicao)
                        .thenComparing(com.microservico.matheus.model.Produto::getNome, String.CASE_INSENSITIVE_ORDER))
                .map(produto -> new ProdutoCardapioResponse(
                        produto.getId(),
                        produto.getNome(),
                        produto.getDescricao(),
                        produto.getCategoria(),
                        BigDecimal.valueOf(produto.getPreco()).setScale(2),
                        produto.getImagemUrl()))
                .toList();
    }
}
