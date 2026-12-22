package com.microservico.matheus.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.microservico.matheus.dto.CategoriaRequest;
import com.microservico.matheus.dto.CategoriaResponse;
import com.microservico.matheus.dto.ProdutoAdminRequest;
import com.microservico.matheus.dto.ProdutoAdminResponse;
import com.microservico.matheus.model.Categoria;
import com.microservico.matheus.model.Produto;
import com.microservico.matheus.repositories.CategoriaRepository;
import com.microservico.matheus.repositories.ProdutoRepository;

@Service
public class GerenciamentoCatalogoService {
    private final ProdutoRepository produtoRepository;
    private final CategoriaRepository categoriaRepository;
    private final ImagemStorageService imagemStorageService;

    public GerenciamentoCatalogoService(
            ProdutoRepository produtoRepository,
            CategoriaRepository categoriaRepository,
            ImagemStorageService imagemStorageService) {
        this.produtoRepository = produtoRepository;
        this.categoriaRepository = categoriaRepository;
        this.imagemStorageService = imagemStorageService;
    }

    @Transactional(readOnly = true)
    public List<ProdutoAdminResponse> listarProdutos() {
        return produtoRepository.findAll(
                        Sort.by("categoria").ascending().and(Sort.by("ordemExibicao").ascending()).and(Sort.by("nome").ascending()))
                .stream().map(this::respostaProduto).toList();
    }

    @Transactional
    @CacheEvict(cacheNames = "catalog", allEntries = true)
    public ProdutoAdminResponse criarProduto(ProdutoAdminRequest request, MultipartFile imagem) {
        validarCategoria(request.categoria());
        validarNomeDuplicado(request.nome(), null);
        Produto produto = new Produto();
        preencherProduto(produto, request);
        String imagemNova = imagemStorageService.guardar(imagem);
        produto.setImagemUrl(imagemNova);
        try {
            return respostaProduto(produtoRepository.save(produto));
        } catch (RuntimeException exception) {
            imagemStorageService.removerUrl(imagemNova);
            throw exception;
        }
    }

    @Transactional
    @CacheEvict(cacheNames = "catalog", allEntries = true)
    public ProdutoAdminResponse atualizarProduto(Long id, ProdutoAdminRequest request, MultipartFile imagem) {
        Produto produto = produtoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado."));
        validarCategoria(request.categoria());
        validarNomeDuplicado(request.nome(), id);
        String imagemAnterior = produto.getImagemUrl();
        preencherProduto(produto, request);
        String imagemNova = imagemStorageService.guardar(imagem);
        if (StringUtils.hasText(imagemNova)) {
            produto.setImagemUrl(imagemNova);
        } else if (request.removerImagem()) {
            produto.setImagemUrl(null);
        }

        try {
            ProdutoAdminResponse response = respostaProduto(produtoRepository.save(produto));
            if (!java.util.Objects.equals(imagemAnterior, produto.getImagemUrl())) {
                imagemStorageService.removerUrl(imagemAnterior);
            }
            return response;
        } catch (RuntimeException exception) {
            if (StringUtils.hasText(imagemNova)) {
                imagemStorageService.removerUrl(imagemNova);
            }
            throw exception;
        }
    }

    @Transactional
    @CacheEvict(cacheNames = "catalog", allEntries = true)
    public void removerProduto(Long id) {
        Produto produto = produtoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado."));
        produtoRepository.delete(produto);
        imagemStorageService.removerUrl(produto.getImagemUrl());
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponse> listarCategorias() {
        return categoriaRepository.findAllByOrderByOrdemExibicaoAscNomeAsc()
                .stream().map(this::respostaCategoria).toList();
    }

    @Transactional
    @CacheEvict(cacheNames = "catalog", allEntries = true)
    public CategoriaResponse criarCategoria(CategoriaRequest request) {
        if (categoriaRepository.existsByNomeIgnoreCase(request.nome().trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe uma categoria com esse nome.");
        }
        return respostaCategoria(categoriaRepository.save(new Categoria(
                request.nome().trim(), limpar(request.descricao()), request.ordemExibicao(), request.ativa())));
    }

    @Transactional
    @CacheEvict(cacheNames = "catalog", allEntries = true)
    public CategoriaResponse atualizarCategoria(Long id, CategoriaRequest request) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoria não encontrada."));
        String nomeAnterior = categoria.getNome();
        String novoNome = request.nome().trim();
        if (!nomeAnterior.equalsIgnoreCase(novoNome)
                && categoriaRepository.existsByNomeIgnoreCase(novoNome)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe uma categoria com esse nome.");
        }
        categoria.setNome(novoNome);
        categoria.setDescricao(limpar(request.descricao()));
        categoria.setOrdemExibicao(request.ordemExibicao());
        categoria.setAtiva(request.ativa());
        if (!nomeAnterior.equals(novoNome)) {
            produtoRepository.findAllByCategoriaIgnoreCase(nomeAnterior)
                    .forEach(produto -> produto.setCategoria(novoNome));
        }
        return respostaCategoria(categoriaRepository.save(categoria));
    }

    @Transactional
    @CacheEvict(cacheNames = "catalog", allEntries = true)
    public void removerCategoria(Long id) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoria não encontrada."));
        if (produtoRepository.existsByCategoriaIgnoreCase(categoria.getNome())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Mova ou remova os produtos antes de excluir esta categoria.");
        }
        categoriaRepository.delete(categoria);
    }

    private void preencherProduto(Produto produto, ProdutoAdminRequest request) {
        produto.setNome(request.nome().trim());
        produto.setDescricao(request.descricao().trim());
        produto.setCategoria(request.categoria().trim());
        produto.setPreco(request.preco().setScale(2, java.math.RoundingMode.HALF_UP).doubleValue());
        produto.setDisponivel(request.disponivel());
        produto.setOrdemExibicao(request.ordemExibicao());
    }

    private void validarCategoria(String name) {
        if (categoriaRepository.findByNomeIgnoreCase(name.trim()).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecione uma categoria cadastrada.");
        }
    }

    private void validarNomeDuplicado(String name, Long id) {
        boolean exists = id == null
                ? produtoRepository.existsByNomeIgnoreCase(name.trim())
                : produtoRepository.existsByNomeIgnoreCaseAndIdNot(name.trim(), id);
        if (exists) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe um produto com esse nome.");
        }
    }

    private ProdutoAdminResponse respostaProduto(Produto produto) {
        return new ProdutoAdminResponse(
                produto.getId(), produto.getNome(), produto.getDescricao(), produto.getCategoria(),
                BigDecimal.valueOf(produto.getPreco()).setScale(2), produto.getImagemUrl(),
                produto.isDisponivel(), produto.getOrdemExibicao());
    }

    private CategoriaResponse respostaCategoria(Categoria categoria) {
        return new CategoriaResponse(
                categoria.getId(), categoria.getNome(), categoria.getDescricao(),
                categoria.getOrdemExibicao(), categoria.isAtiva(),
                produtoRepository.countByCategoriaIgnoreCase(categoria.getNome()));
    }

    private String limpar(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
