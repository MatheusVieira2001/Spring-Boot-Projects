package com.microservico.matheus.dto;

public record SiteProfileResponse(
        String nomeProduto,
        String slogan,
        String tituloDestaque,
        String textoDestaque,
        String tituloSobre,
        String textoSobre,
        String logoUrl) {
}
