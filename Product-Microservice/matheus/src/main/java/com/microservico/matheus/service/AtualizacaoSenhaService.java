package com.microservico.matheus.service;

import java.nio.charset.StandardCharsets;

import org.springframework.http.HttpStatus;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.microservico.matheus.dto.AlterarSenhaRequest;
import com.microservico.matheus.repositories.AdministradorRepository;

@Service
@Profile({"admin", "internal"})
public class AtualizacaoSenhaService {
    private final AdministradorRepository repository;
    private final PasswordEncoder passwordEncoder;

    public AtualizacaoSenhaService(AdministradorRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void alterar(String usuario, AlterarSenhaRequest request) {
        if (request.novaSenha().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A nova senha pode ter no máximo 72 bytes UTF-8.");
        }
        var administrator = repository.findByUsuarioIgnoreCase(usuario)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        if (!passwordEncoder.matches(request.senhaAtual(), administrator.getSenhaHash())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A senha atual não confere.");
        }
        administrator.setSenhaHash(passwordEncoder.encode(request.novaSenha()));
        repository.save(administrator);
    }
}
