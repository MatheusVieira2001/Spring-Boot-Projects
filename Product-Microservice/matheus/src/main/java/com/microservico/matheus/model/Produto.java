package com.microservico.matheus.model;

import java.io.Serializable;

import org.springframework.hateoas.RepresentationModel;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
@Entity
@Table(name="produto")
public class Produto extends RepresentationModel<Produto> implements Serializable{
	 private static final long serialVersionUID = 1L;
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@NotBlank(message = "O nome do produto é obrigatório")
	private String nome;
	
	@NotBlank(message = "A descricao do produto é obrigatório")
	private String descricao;
	
	@NotBlank(message = "A categoria do produto é obrigatório")
	private String categoria;
	
	@NotNull(message = "o preco do produto é obrigatório")
    @PositiveOrZero(message = "O preço do produto deve ser um valor positivo ou zero")
	private double preco;

	@Column(name = "imagem_url", length = 255)
	private String imagemUrl;

	@Column(name = "disponivel", nullable = false, columnDefinition = "boolean default true")
	private boolean disponivel = true;

	@Column(name = "ordem_exibicao", nullable = false, columnDefinition = "integer default 0")
	private int ordemExibicao;

	public Produto() {
	}

	public Produto(Long id, String nome, String descricao, String categoria, double preco) {
		this.id = id;
		this.nome = nome;
		this.descricao = descricao;
		this.categoria = categoria;
		this.preco = preco;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}

	public String getCategoria() {
		return categoria;
	}

	public void setCategoria(String categoria) {
		this.categoria = categoria;
	}

	public double getPreco() {
		return preco;
	}

	public void setPreco(double preco) {
		this.preco = preco;
	}

	public String getImagemUrl() {
		return imagemUrl;
	}

	public void setImagemUrl(String imagemUrl) {
		this.imagemUrl = imagemUrl;
	}

	public boolean isDisponivel() {
		return disponivel;
	}

	public void setDisponivel(boolean disponivel) {
		this.disponivel = disponivel;
	}

	public int getOrdemExibicao() {
		return ordemExibicao;
	}

	public void setOrdemExibicao(int ordemExibicao) {
		this.ordemExibicao = ordemExibicao;
	}
	
	

	
	
}
