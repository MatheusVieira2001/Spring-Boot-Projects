package com.microservico.matheus.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "comanda")
public class Comanda {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String codigo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "mesa_id", nullable = false)
    private Mesa mesa;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private StatusComanda status = StatusComanda.ABERTA;

    @Column(nullable = false)
    private LocalDateTime abertaEm;

    private LocalDateTime fechadaEm;

    @Column(precision = 10, scale = 2)
    private BigDecimal totalFinal;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "forma_pagamento_id")
    private FormaPagamento formaPagamento;

    @Column(length = 80)
    private String formaPagamentoNome;

    protected Comanda() {
    }

    public Comanda(String codigo, Mesa mesa) {
        this.codigo = codigo;
        this.mesa = mesa;
    }

    @PrePersist
    void aoCriar() {
        if (abertaEm == null) {
            abertaEm = LocalDateTime.now();
        }
        if (status == null) {
            status = StatusComanda.ABERTA;
        }
    }

    public Long getId() {
        return id;
    }

    public String getCodigo() {
        return codigo;
    }

    public Mesa getMesa() {
        return mesa;
    }

    public StatusComanda getStatus() {
        return status;
    }

    public void setStatus(StatusComanda status) {
        this.status = status;
    }

    public LocalDateTime getAbertaEm() {
        return abertaEm;
    }

    public LocalDateTime getFechadaEm() {
        return fechadaEm;
    }

    public BigDecimal getTotalFinal() {
        return totalFinal;
    }

    public void setTotalFinal(BigDecimal totalFinal) {
        this.totalFinal = totalFinal;
    }

    public FormaPagamento getFormaPagamento() {
        return formaPagamento;
    }

    public void setFormaPagamento(FormaPagamento formaPagamento) {
        this.formaPagamento = formaPagamento;
        this.formaPagamentoNome = formaPagamento == null ? null : formaPagamento.getNome();
    }

    public String getFormaPagamentoNome() {
        return formaPagamentoNome;
    }

    public void setFechadaEm(LocalDateTime fechadaEm) {
        this.fechadaEm = fechadaEm;
    }
}
