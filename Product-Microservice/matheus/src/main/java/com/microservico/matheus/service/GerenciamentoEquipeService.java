package com.microservico.matheus.service;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.microservico.matheus.dto.AtualizarAcessoUsuarioRequest;
import com.microservico.matheus.dto.CriarUsuarioEquipeRequest;
import com.microservico.matheus.dto.UsuarioEquipeResponse;
import com.microservico.matheus.model.Administrador;
import com.microservico.matheus.model.PermissaoEquipe;
import com.microservico.matheus.repositories.AdministradorRepository;

@Service
@Profile("admin")
public class GerenciamentoEquipeService {
    private final AdministradorRepository repository;
    private final PasswordEncoder passwordEncoder;

    public GerenciamentoEquipeService(
            AdministradorRepository repository,
            PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public java.util.List<UsuarioEquipeResponse> listar() {
        return repository.findAllByOrderByUsuarioAsc().stream()
                .map(this::resposta)
                .toList();
    }

    @Transactional
    public UsuarioEquipeResponse criar(CriarUsuarioEquipeRequest request) {
        String usuario = request.usuario().trim();
        if (repository.existsByUsuarioIgnoreCase(usuario)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe um usuário com esse nome.");
        }
        validarTamanhoSenha(request.senha());
        Administrador administrator = new Administrador(usuario, passwordEncoder.encode(request.senha()));
        administrator.setPermissoes(validarPermissoes(request.permissoes()));
        return resposta(repository.save(administrator));
    }

    @Transactional
    public UsuarioEquipeResponse atualizar(Long id, AtualizarAcessoUsuarioRequest request) {
        Administrador administrator = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado."));
        if (administrator.isAdministradorPrincipal()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A conta administrativa principal não pode ser desativada nem ter suas permissões alteradas.");
        }
        administrator.setAtivo(request.ativo());
        administrator.setPermissoes(validarPermissoes(request.permissoes()));
        if (request.senha() != null && !request.senha().isBlank()) {
            validarTamanhoSenha(request.senha());
            administrator.setSenhaHash(passwordEncoder.encode(request.senha()));
        }
        return resposta(repository.save(administrator));
    }

    private Set<String> validarPermissoes(Set<String> permissoes) {
        Set<String> permitidas = Arrays.stream(PermissaoEquipe.values())
                .map(Enum::name)
                .collect(Collectors.toSet());
        TreeSet<String> result = new TreeSet<>();
        for (String permissao : permissoes) {
            if (!permitidas.contains(permissao)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Uma ou mais permissões são inválidas.");
            }
            result.add(permissao);
        }
        return result;
    }

    private void validarTamanhoSenha(String senha) {
        if (senha.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A senha pode ter no máximo 72 bytes UTF-8.");
        }
    }

    private UsuarioEquipeResponse resposta(Administrador administrator) {
        Set<String> permissions = administrator.isAdministradorPrincipal()
                ? Arrays.stream(PermissaoEquipe.values()).map(Enum::name).collect(Collectors.toCollection(TreeSet::new))
                : new TreeSet<>(administrator.getPermissoes());
        if (administrator.isAdministradorPrincipal()) {
            permissions.add("USUARIOS_GERENCIAR");
        }
        return new UsuarioEquipeResponse(
                administrator.getId(),
                administrator.getUsuario(),
                administrator.isAtivo(),
                administrator.isAdministradorPrincipal(),
                permissions);
    }
}
