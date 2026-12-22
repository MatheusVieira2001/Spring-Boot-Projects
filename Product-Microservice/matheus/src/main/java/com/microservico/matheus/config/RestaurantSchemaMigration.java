package com.microservico.matheus.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("admin")
public class RestaurantSchemaMigration implements ApplicationRunner {
    private final JdbcTemplate jdbcTemplate;

    public RestaurantSchemaMigration(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments arguments) {
        jdbcTemplate.execute("ALTER TABLE pedido DROP CONSTRAINT IF EXISTS pedido_status_check");
        jdbcTemplate.execute("""
                ALTER TABLE pedido ADD CONSTRAINT pedido_status_check
                CHECK (status IN (
                    'NOVO', 'CONFIRMADO', 'EM_PREPARO', 'ENVIADO_COZINHA',
                    'PRONTO', 'SAIU_PARA_ENTREGA', 'ENTREGUE', 'FINALIZADO', 'CANCELADO'
                ))
                """);
        jdbcTemplate.execute("ALTER TABLE pedido DROP CONSTRAINT IF EXISTS pedido_tipo_entrega_check");
        jdbcTemplate.execute("""
                ALTER TABLE pedido ADD CONSTRAINT pedido_tipo_entrega_check
                CHECK (tipo_entrega IN ('DELIVERY', 'RETIRADA', 'SALAO'))
                """);
    }
}
