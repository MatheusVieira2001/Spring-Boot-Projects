package com.microservico.matheus.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("admin")
public class AdministradorPrincipalMigration implements ApplicationRunner {
    private final JdbcTemplate jdbcTemplate;

    public AdministradorPrincipalMigration(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments arguments) {
        jdbcTemplate.update("""
                UPDATE administrador
                SET administrador_principal = TRUE
                WHERE id = (SELECT MIN(id) FROM administrador)
                  AND NOT EXISTS (
                      SELECT 1 FROM administrador WHERE administrador_principal = TRUE
                  )
                """);
    }
}
