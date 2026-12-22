package com.microservico.matheus.controller;

import java.util.Arrays;
import java.util.List;

import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.microservico.matheus.dto.AtualizarAcessoUsuarioRequest;
import com.microservico.matheus.dto.CriarUsuarioEquipeRequest;
import com.microservico.matheus.dto.PermissaoEquipeResponse;
import com.microservico.matheus.dto.UsuarioEquipeResponse;
import com.microservico.matheus.model.PermissaoEquipe;
import com.microservico.matheus.service.GerenciamentoEquipeService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin/users")
@Profile("admin")
public class EquipeAdminController {
    private final GerenciamentoEquipeService service;

    public EquipeAdminController(GerenciamentoEquipeService service) {
        this.service = service;
    }

    @GetMapping
    public List<UsuarioEquipeResponse> listar() {
        return service.listar();
    }

    @GetMapping("/permissions")
    public List<PermissaoEquipeResponse> permissoes() {
        return Arrays.stream(PermissaoEquipe.values())
                .map(permission -> new PermissaoEquipeResponse(
                        permission.name(), permission.getArea(), permission.getDescricao()))
                .toList();
    }

    @PostMapping
    public ResponseEntity<UsuarioEquipeResponse> criar(@Valid @RequestBody CriarUsuarioEquipeRequest request) {
        return ResponseEntity.status(201).body(service.criar(request));
    }

    @PutMapping("/{id}")
    public UsuarioEquipeResponse atualizar(
            @PathVariable Long id,
            @Valid @RequestBody AtualizarAcessoUsuarioRequest request) {
        return service.atualizar(id, request);
    }
}
