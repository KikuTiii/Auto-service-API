package com.example.autoserviceapi.domain;

import java.math.BigDecimal;
import java.util.Objects;

public class ItemPecaOs {

    private Long id;

    private OrdemServico ordemServico;

    private PecaInsumo pecaInsumo;

    private int quantidade;

    private BigDecimal precoUnitarioAplicado;

    public ItemPecaOs() {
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

    public static ItemPecaOs reconstituir(
            Long id,
            OrdemServico ordemServico,
            PecaInsumo pecaInsumo,
            int quantidade,
            BigDecimal precoUnitarioAplicado
    ) {
        ItemPecaOs item = new ItemPecaOs();
        item.id = id;
        item.ordemServico = ordemServico;
        item.pecaInsumo = pecaInsumo;
        item.quantidade = quantidade;
        item.precoUnitarioAplicado = precoUnitarioAplicado;
        return item;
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
