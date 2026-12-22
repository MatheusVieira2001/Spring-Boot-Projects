package com.microservico.matheus.controller;

import java.util.Set;
import java.util.stream.Collectors;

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
@RequestMapping("/api/internal/account")
@Profile("internal")
public class ContaInternaController {
    private final AtualizacaoSenhaService atualizacaoSenhaService;

    public ContaInternaController(AtualizacaoSenhaService atualizacaoSenhaService) {
        this.atualizacaoSenhaService = atualizacaoSenhaService;
    }

    @GetMapping
    public InternalAccountResponse consultar(Authentication authentication) {
        Set<String> permissions = authentication.getAuthorities().stream()
                .map(authority -> authority.getAuthority())
                .filter(authority -> !authority.startsWith("ROLE_"))
                .collect(Collectors.toUnmodifiableSet());
        boolean administrator = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        return new InternalAccountResponse(authentication.getName(), administrator, permissions);
    }

    @PutMapping("/password")
    public ResponseEntity<Void> alterarSenha(
            Authentication authentication,
            @Valid @RequestBody AlterarSenhaRequest request) {
        atualizacaoSenhaService.alterar(authentication.getName(), request);
        return ResponseEntity.noContent().build();
    }

    public record InternalAccountResponse(String usuario, boolean administradorPrincipal, Set<String> permissoes) {
    }
}
