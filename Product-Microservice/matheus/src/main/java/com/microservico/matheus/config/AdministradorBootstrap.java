package com.microservico.matheus.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;

import com.microservico.matheus.model.Administrador;
import com.microservico.matheus.repositories.AdministradorRepository;

@Configuration
@Profile("admin")
public class AdministradorBootstrap {
    @Bean
    CommandLineRunner provisionarAdministrador(
            AdministradorRepository repository,
            PasswordEncoder passwordEncoder,
            @Value("${delivery.bootstrap.admin.username:}") String username,
            @Value("${delivery.bootstrap.admin.password:}") String password) {
        return args -> {
            if (repository.count() > 0) {
                return;
            }
            if (!StringUtils.hasText(username) || !StringUtils.hasText(password)) {
                throw new IllegalStateException(
                        "Banco sem administrador. Defina as credenciais de bootstrap DELIVERY_ADMIN_USERNAME e DELIVERY_ADMIN_PASSWORD no .env e reinicie.");
            }
            if (username.trim().length() > 80 || password.length() < 12
                    || password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
                throw new IllegalStateException(
                        "A conta inicial requer usuário de até 80 caracteres e senha de 12 a 72 bytes UTF-8.");
            }
            repository.save(new Administrador(username.trim(), passwordEncoder.encode(password), true));
        };
    }
}
