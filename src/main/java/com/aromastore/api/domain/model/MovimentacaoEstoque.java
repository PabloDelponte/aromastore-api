package com.aromastore.api.domain.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "movimentacoes_estoque")
public class MovimentacaoEstoque {

    public enum Tipo {
        ENTRADA,
        SAIDA
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "estoque_id", nullable = false)
    private Estoque estoque;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Tipo tipo;

    @Column(nullable = false)
    private Integer quantidade;

    @Column(nullable = false)
    private Integer saldoAnterior;

    @Column(nullable = false)
    private Integer saldoAtual;

    @Column(nullable = false)
    private LocalDateTime dataMovimentacao;

    public MovimentacaoEstoque() {
    }

    public MovimentacaoEstoque(
            Estoque estoque,
            Tipo tipo,
            Integer quantidade,
            Integer saldoAnterior,
            Integer saldoAtual) {

        this.estoque = estoque;
        this.tipo = tipo;
        this.quantidade = quantidade;
        this.saldoAnterior = saldoAnterior;
        this.saldoAtual = saldoAtual;
        this.dataMovimentacao = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Estoque getEstoque() {
        return estoque;
    }

    public Tipo getTipo() {
        return tipo;
    }

    public Integer getQuantidade() {
        return quantidade;
    }

    public Integer getSaldoAnterior() {
        return saldoAnterior;
    }

    public Integer getSaldoAtual() {
        return saldoAtual;
    }

    public LocalDateTime getDataMovimentacao() {
        return dataMovimentacao;
    }
}