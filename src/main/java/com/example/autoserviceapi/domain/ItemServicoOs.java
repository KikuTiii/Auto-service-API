package com.example.autoserviceapi.domain;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.Objects;

@Entity
@Table(name = "item_servico_os")
public class ItemServicoOs {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "item_servico_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ordem_servico_id", nullable = false)
    private OrdemServico ordemServico;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "servico_id", nullable = false)
    private Servico servico;

    @Column(name = "preco_unitario_aplicado", nullable = false, precision = 12, scale = 2)
    private BigDecimal precoUnitarioAplicado;

    protected ItemServicoOs() {
    }

    public ItemServicoOs(OrdemServico ordemServico, Servico servico) {
        this.ordemServico = Objects.requireNonNull(ordemServico);
        this.servico = Objects.requireNonNull(servico);
        this.precoUnitarioAplicado = Objects.requireNonNull(servico.getPrecoAtual());
    }

    public Long getId() {
        return id;
    }

    public OrdemServico getOrdemServico() {
        return ordemServico;
    }

    public Servico getServico() {
        return servico;
    }

    public BigDecimal getPrecoUnitarioAplicado() {
        return precoUnitarioAplicado;
    }
}
