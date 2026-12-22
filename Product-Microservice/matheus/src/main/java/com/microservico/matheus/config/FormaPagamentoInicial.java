package com.microservico.matheus.config;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import com.microservico.matheus.model.FormaPagamento;
import com.microservico.matheus.repositories.FormaPagamentoRepository;

@Configuration
@Profile("admin")
public class FormaPagamentoInicial {
    @Bean
    CommandLineRunner provisionarFormasPagamento(FormaPagamentoRepository repository) {
        return args -> {
            if (repository.count() > 0) {
                return;
            }
            List<FormaPagamento> defaults = List.of(
                    new FormaPagamento("Pix", 1),
                    new FormaPagamento("Cartão de crédito", 2),
                    new FormaPagamento("Cartão de débito", 3),
                    new FormaPagamento("Ticket / vale-refeição", 4),
                    new FormaPagamento("Dinheiro", 5));
            repository.saveAll(defaults);
        };
    }
}
