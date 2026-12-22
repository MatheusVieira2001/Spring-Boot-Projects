package com.microservico.matheus.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "site_profile")
public class SiteProfile {
    public static final long DEFAULT_ID = 1L;

    @Id
    private Long id = DEFAULT_ID;

    @Column(name = "product_name", nullable = false, length = 60)
    private String nomeProduto;

    @Column(nullable = false, length = 100)
    private String slogan;

    @Column(name = "hero_title", nullable = false, length = 120)
    private String tituloDestaque;

    @Column(name = "hero_text", nullable = false, length = 350)
    private String textoDestaque;

    @Column(name = "about_title", nullable = false, length = 120)
    private String tituloSobre;

    @Column(name = "about_text", nullable = false, length = 350)
    private String textoSobre;

    @Column(name = "logo_url", length = 255)
    private String logoUrl;

    protected SiteProfile() {
    }

    public static SiteProfile defaults() {
        SiteProfile profile = new SiteProfile();
        profile.nomeProduto = "VieiraFood";
        profile.slogan = "SABOR QUE REÚNE";
        profile.tituloDestaque = "Hoje combina com comida boa.";
        profile.textoDestaque = "Escolha seus favoritos e receba um pedido preparado com carinho.";
        profile.tituloSobre = "Comida de verdade, feita na hora.";
        profile.textoSobre = "Ingredientes escolhidos com cuidado e uma cozinha pronta para receber você.";
        return profile;
    }

    public Long getId() {
        return id;
    }

    public String getNomeProduto() {
        return nomeProduto;
    }

    public void setNomeProduto(String nomeProduto) {
        this.nomeProduto = nomeProduto;
    }

    public String getSlogan() {
        return slogan;
    }

    public void setSlogan(String slogan) {
        this.slogan = slogan;
    }

    public String getTituloDestaque() {
        return tituloDestaque;
    }

    public void setTituloDestaque(String tituloDestaque) {
        this.tituloDestaque = tituloDestaque;
    }

    public String getTextoDestaque() {
        return textoDestaque;
    }

    public void setTextoDestaque(String textoDestaque) {
        this.textoDestaque = textoDestaque;
    }

    public String getTituloSobre() {
        return tituloSobre;
    }

    public void setTituloSobre(String tituloSobre) {
        this.tituloSobre = tituloSobre;
    }

    public String getTextoSobre() {
        return textoSobre;
    }

    public void setTextoSobre(String textoSobre) {
        this.textoSobre = textoSobre;
    }

    public String getLogoUrl() {
        return logoUrl;
    }

    public void setLogoUrl(String logoUrl) {
        this.logoUrl = logoUrl;
    }
}
