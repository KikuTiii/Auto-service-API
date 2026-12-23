package com.example.autoserviceapi.domain;

import com.example.autoserviceapi.domain.enums.TipoPecaInsumo;
import com.example.autoserviceapi.exception.MovimentacaoEstoqueException;

import java.math.BigDecimal;

public class PecaInsumo {

    private Long id;

    private String nome;

    private TipoPecaInsumo tipo;

    private BigDecimal precoAtual;

    private Integer quantidadeEstoque = 0;


    public PecaInsumo() {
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
