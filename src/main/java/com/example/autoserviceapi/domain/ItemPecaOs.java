package com.example.autoserviceapi.domain;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.Objects;

@Entity
@Table(name = "item_peca_os")
public class ItemPecaOs {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "item_peca_os_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ordem_servico_id", nullable = false)
    private OrdemServico ordemServico;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "peca_insumo_id", nullable = false)
    private PecaInsumo pecaInsumo;

    @Column(nullable = false)
    private int quantidade;

    @Column(name = "preco_unitario_aplicado", nullable = false, precision = 12, scale = 2)
    private BigDecimal precoUnitarioAplicado;

    protected ItemPecaOs() {
    }

    public ItemPecaOs(OrdemServico ordemServico, PecaInsumo pecaInsumo, int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade precisa ser maior que zero.");
        }
        this.quantidade = quantidade;
        this.ordemServico = Objects.requireNonNull(ordemServico);
        this.pecaInsumo = Objects.requireNonNull(pecaInsumo);
        this.precoUnitarioAplicado = Objects.requireNonNull(pecaInsumo.getPrecoAtual());
    }

    public Long getId() {
        return id;
    }

    public OrdemServico getOrdemServico() {
        return ordemServico;
    }

    public PecaInsumo getPecaInsumo() {
        return pecaInsumo;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public BigDecimal getPrecoUnitarioAplicado() {
        return precoUnitarioAplicado;
    }
}
