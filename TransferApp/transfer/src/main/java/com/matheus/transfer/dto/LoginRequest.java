package com.matheus.transfer.dto;

import lombok.Data;

@Data
public class LoginRequest {
    // Id do usuário simplificado
    private String username;
    // Senha do usuário
    private String password;
}
