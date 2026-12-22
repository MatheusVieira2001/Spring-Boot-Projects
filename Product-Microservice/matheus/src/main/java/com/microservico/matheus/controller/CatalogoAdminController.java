package com.microservico.matheus.controller;

import java.net.URI;
import java.util.List;

import org.springframework.context.annotation.Profile;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.microservico.matheus.dto.CategoriaRequest;
import com.microservico.matheus.dto.CategoriaResponse;
import com.microservico.matheus.dto.ProdutoAdminRequest;
import com.microservico.matheus.dto.ProdutoAdminResponse;
import com.microservico.matheus.service.GerenciamentoCatalogoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin")
@Validated
@Profile("admin")
public class CatalogoAdminController {
    private final GerenciamentoCatalogoService catalogoService;

    public CatalogoAdminController(GerenciamentoCatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    @GetMapping("/products")
    public List<ProdutoAdminResponse> listarProdutos() {
        return catalogoService.listarProdutos();
    }

    @PostMapping(value = "/products", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProdutoAdminResponse> criarProduto(
            @RequestPart("produto") @Valid ProdutoAdminRequest produto,
            @RequestPart(value = "imagem", required = false) MultipartFile imagem) {
        ProdutoAdminResponse created = catalogoService.criarProduto(produto, imagem);
        return ResponseEntity.created(URI.create("/api/admin/products/" + created.id())).body(created);
    }

    @PutMapping(value = "/products/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ProdutoAdminResponse atualizarProduto(
            @PathVariable Long id,
            @RequestPart("produto") @Valid ProdutoAdminRequest produto,
            @RequestPart(value = "imagem", required = false) MultipartFile imagem) {
        return catalogoService.atualizarProduto(id, produto, imagem);
    }

    @DeleteMapping("/products/{id}")
    public ResponseEntity<Void> removerProduto(@PathVariable Long id) {
        catalogoService.removerProduto(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/categories")
    public List<CategoriaResponse> listarCategorias() {
        return catalogoService.listarCategorias();
    }

    @PostMapping("/categories")
    public ResponseEntity<CategoriaResponse> criarCategoria(@Valid @RequestBody CategoriaRequest request) {
        CategoriaResponse created = catalogoService.criarCategoria(request);
        return ResponseEntity.created(URI.create("/api/admin/categories/" + created.id())).body(created);
    }

    @PutMapping("/categories/{id}")
    public CategoriaResponse atualizarCategoria(
            @PathVariable Long id,
            @Valid @RequestBody CategoriaRequest request) {
        return catalogoService.atualizarCategoria(id, request);
    }

    @DeleteMapping("/categories/{id}")
    public ResponseEntity<Void> removerCategoria(@PathVariable Long id) {
        catalogoService.removerCategoria(id);
        return ResponseEntity.noContent().build();
    }
}
