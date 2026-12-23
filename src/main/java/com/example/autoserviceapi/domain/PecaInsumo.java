package com.example.autoserviceapi.domain;

import com.example.autoserviceapi.domain.enums.TipoPecaInsumo;
import com.example.autoserviceapi.exception.MovimentacaoEstoqueException;
import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "peca_insumo")
public class PecaInsumo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "peca_insumo_id")
    private Long id;

    @Column(nullable = false, length = 150)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 6)
    private TipoPecaInsumo tipo;

    @Column(name = "preco_atual", nullable = false, precision = 12, scale = 2)
    private BigDecimal precoAtual;

    @Column(name = "quantidade_estoque", nullable = false)
    private Integer quantidadeEstoque = 0;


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

    public TipoPecaInsumo getTipo() {
        return tipo;
    }

    public void setTipo(TipoPecaInsumo tipo) {
        this.tipo = tipo;
    }

    public BigDecimal getPrecoAtual() {
        return precoAtual;
    }

    public void setPrecoAtual(BigDecimal precoAtual) {
        this.precoAtual = precoAtual;
    }

    public Integer getQuantidadeEstoque() {
        return quantidadeEstoque;
    }

    public void setQuantidadeEstoque(Integer quantidadeEstoque) {
        this.quantidadeEstoque = quantidadeEstoque;
    }

    public void registrarEntrada(int quantidade) {
        if (quantidade <= 0) {
            throw new MovimentacaoEstoqueException("A quantidade de entrada deve ser maior que zero.");
        }
        long novoSaldo = (long) quantidadeEstoque + quantidade;
        if (novoSaldo > Integer.MAX_VALUE) {
            throw new MovimentacaoEstoqueException("A entrada excede o saldo máximo permitido.");
        }
        this.quantidadeEstoque = (int) novoSaldo;
    }

    public void registrarSaida(int quantidade) {
        validarSaida(quantidade);
        this.quantidadeEstoque -= quantidade;
    }

    public void validarSaida(int quantidade) {
        if (quantidade <= 0) {
            throw new MovimentacaoEstoqueException("A quantidade de saída deve ser maior que zero.");
        }
        if (quantidade > quantidadeEstoque) {
            throw new MovimentacaoEstoqueException("Saldo insuficiente para registrar a saída.");
        }
    }
}
