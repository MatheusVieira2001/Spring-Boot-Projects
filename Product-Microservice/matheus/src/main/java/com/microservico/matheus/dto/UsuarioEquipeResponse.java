package com.microservico.matheus.dto;

import java.util.Set;

public record UsuarioEquipeResponse(
        Long id,
        String usuario,
        boolean ativo,
        boolean administradorPrincipal,
        Set<String> permissoes) {
}
