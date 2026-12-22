package com.microservico.matheus.controller;

import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.microservico.matheus.dto.AlterarSenhaRequest;
import com.microservico.matheus.service.AtualizacaoSenhaService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin/account")
@Profile("admin")
public class ContaAdminController {
    private final AtualizacaoSenhaService atualizacaoSenhaService;

    public ContaAdminController(AtualizacaoSenhaService atualizacaoSenhaService) {
        this.atualizacaoSenhaService = atualizacaoSenhaService;
    }

    @GetMapping
    public AccountResponse consultar(Authentication authentication) {
        return new AccountResponse(authentication.getName());
    }

    @PutMapping("/password")
    public ResponseEntity<Void> alterarSenha(Authentication authentication, @Valid @RequestBody AlterarSenhaRequest request) {
        atualizacaoSenhaService.alterar(authentication.getName(), request);
        return ResponseEntity.noContent().build();
    }

    public record AccountResponse(String usuario) {
    }
}
