package com.microservico.matheus.model;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "administrador")
public class Administrador {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 80)
    private String usuario;

    @Column(name = "senha_hash", nullable = false, length = 100)
    private String senhaHash;

    @Column(nullable = false, columnDefinition = "boolean default true")
    private boolean ativo = true;

    @Column(name = "administrador_principal", nullable = false, columnDefinition = "boolean default false")
    private boolean administradorPrincipal;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "administrador_permissao",
            joinColumns = @JoinColumn(name = "administrador_id"),
            uniqueConstraints = @UniqueConstraint(
                    name = "uk_administrador_permissao",
                    columnNames = {"administrador_id", "permissao"}))
    @Column(name = "permissao", nullable = false, length = 40)
    private Set<String> permissoes = new HashSet<>();

    protected Administrador() {
    }

    public Administrador(String usuario, String senhaHash) {
        this(usuario, senhaHash, false);
    }

    public Administrador(String usuario, String senhaHash, boolean administradorPrincipal) {
        this.usuario = usuario;
        this.senhaHash = senhaHash;
        this.administradorPrincipal = administradorPrincipal;
    }

    public Long getId() {
        return id;
    }

    public String getUsuario() {
        return usuario;
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public void setSenhaHash(String senhaHash) {
        this.senhaHash = senhaHash;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public boolean isAdministradorPrincipal() {
        return administradorPrincipal;
    }

    public Set<String> getPermissoes() {
        return permissoes;
    }

    public void setPermissoes(Set<String> permissoes) {
        this.permissoes.clear();
        if (permissoes != null) {
            this.permissoes.addAll(permissoes);
        }
    }
}
