package com.microservico.matheus.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.context.annotation.Profile;

import com.microservico.matheus.dto.ProdutoCardapioResponse;
import com.microservico.matheus.service.CardapioService;

@RestController
@RequestMapping("/api/menu")
@Profile({"storefront", "internal"})
public class CardapioController {
    private final CardapioService cardapioService;

    public CardapioController(CardapioService cardapioService) {
        this.cardapioService = cardapioService;
    }

    @GetMapping
    public List<ProdutoCardapioResponse> listar() {
        return cardapioService.listar();
    }
}
