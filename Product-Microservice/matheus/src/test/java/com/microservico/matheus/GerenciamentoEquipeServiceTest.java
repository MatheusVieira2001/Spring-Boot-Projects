package com.microservico.matheus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import com.microservico.matheus.dto.AtualizarAcessoUsuarioRequest;
import com.microservico.matheus.dto.CriarUsuarioEquipeRequest;
import com.microservico.matheus.model.Administrador;
import com.microservico.matheus.repositories.AdministradorRepository;
import com.microservico.matheus.service.GerenciamentoEquipeService;

@ExtendWith(MockitoExtension.class)
class GerenciamentoEquipeServiceTest {
    @Mock
    private AdministradorRepository repository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private GerenciamentoEquipeService service;

    @Test
    void criaUsuarioComSenhaHashEPermissoesSolicitadas() {
        when(repository.existsByUsuarioIgnoreCase("cozinha")).thenReturn(false);
        when(passwordEncoder.encode("SenhaForte-Equipe-2026")).thenReturn("bcrypt-hash");
        when(repository.save(any(Administrador.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.criar(new CriarUsuarioEquipeRequest(
                " cozinha ",
                "SenhaForte-Equipe-2026",
                Set.of("COZINHA_VISUALIZAR", "COZINHA_ATUALIZAR")));

        assertEquals("cozinha", response.usuario());
        assertEquals(Set.of("COZINHA_VISUALIZAR", "COZINHA_ATUALIZAR"), response.permissoes());
        assertTrue(response.ativo());
        verify(repository).save(any(Administrador.class));
    }

    @Test
    void naoPermiteConcederPermissaoDeGerenciarUsuarios() {
        when(repository.existsByUsuarioIgnoreCase("salao")).thenReturn(false);
        when(passwordEncoder.encode("SenhaForte-Equipe-2026")).thenReturn("bcrypt-hash");

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> service.criar(new CriarUsuarioEquipeRequest(
                        "salao",
                        "SenhaForte-Equipe-2026",
                        Set.of("USUARIOS_GERENCIAR"))));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        verify(repository, never()).save(any(Administrador.class));
    }

    @Test
    void naoPermiteAlterarContaPrincipal() {
        when(repository.findById(1L)).thenReturn(Optional.of(new Administrador("admin", "hash", true)));

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> service.atualizar(1L, new AtualizarAcessoUsuarioRequest(false, Set.of(), null)));

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        verify(repository, never()).save(any(Administrador.class));
    }

    @Test
    void atualizaSenhaDaEquipeSomenteComNovoHash() {
        Administrador administrator = new Administrador("salao", "old-hash");
        when(repository.findById(2L)).thenReturn(Optional.of(administrator));
        when(passwordEncoder.encode("NovaSenha-Segura-2026")).thenReturn("new-hash");
        when(repository.save(administrator)).thenReturn(administrator);

        service.atualizar(2L, new AtualizarAcessoUsuarioRequest(
                true, Set.of("COMANDA_ABRIR"), "NovaSenha-Segura-2026"));

        assertEquals("new-hash", administrator.getSenhaHash());
        verify(passwordEncoder).encode("NovaSenha-Segura-2026");
        verify(repository).save(administrator);
    }

    @Test
    void senhaVaziaMantemHashAtual() {
        Administrador administrator = new Administrador("salao", "old-hash");
        when(repository.findById(2L)).thenReturn(Optional.of(administrator));
        when(repository.save(administrator)).thenReturn(administrator);

        service.atualizar(2L, new AtualizarAcessoUsuarioRequest(true, Set.of("COMANDA_ABRIR"), null));

        assertEquals("old-hash", administrator.getSenhaHash());
        verify(passwordEncoder, never()).encode(any());
    }
}
