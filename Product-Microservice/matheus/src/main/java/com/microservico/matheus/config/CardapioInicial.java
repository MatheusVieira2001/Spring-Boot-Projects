package com.microservico.matheus.config;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import com.microservico.matheus.model.Categoria;
import com.microservico.matheus.model.Produto;
import com.microservico.matheus.repositories.CategoriaRepository;
import com.microservico.matheus.repositories.ProdutoRepository;

@Configuration
@Profile("admin")
public class CardapioInicial {
    @Bean
    CommandLineRunner inserirCardapioDeExemplo(
            ProdutoRepository repository,
            CategoriaRepository categoriaRepository) {
        return args -> {
            if (repository.count() == 0) {
                List<Produto> produtos = List.of(
                        produto("Margherita da Casa", "Pizzas", "Molho de tomate, muçarela, manjericão e azeite.", 42.90),
                        produto("Pepperoni", "Pizzas", "Muçarela, pepperoni e toque de orégano.", 49.90),
                        produto("Quatro Queijos", "Pizzas", "Muçarela, parmesão, provolone e gorgonzola.", 52.90),
                        produto("Clássico da Brasa", "Hambúrgueres", "Pão brioche, carne 160 g, queijo e molho da casa.", 34.90),
                        produto("Duplo Cheddar", "Hambúrgueres", "Dois discos de carne, cheddar cremoso e cebola.", 42.90),
                        produto("Batata crocante", "Acompanhamentos", "Porção de batatas douradas com páprica.", 18.90),
                        produto("Anéis de cebola", "Acompanhamentos", "Anéis empanados, crocantes por fora.", 19.90),
                        produto("Refrigerante lata", "Bebidas", "Lata gelada de 350 ml.", 7.00),
                        produto("Limonada da casa", "Bebidas", "Limonada fresca feita na hora.", 9.90));
                repository.saveAll(produtos);
            }

            int order = 0;
            for (String category : repository.findAll().stream()
                    .map(Produto::getCategoria).distinct().toList()) {
                if (!categoriaRepository.existsByNomeIgnoreCase(category)) {
                    categoriaRepository.save(new Categoria(category, null, order, true));
                }
                order++;
            }
        };
    }

    private Produto produto(String nome, String categoria, String descricao, double preco) {
        Produto produto = new Produto();
        produto.setNome(nome);
        produto.setCategoria(categoria);
        produto.setDescricao(descricao);
        produto.setPreco(preco);
        return produto;
    }
}
