package com.example.autoserviceapi.adapter.out.persistence.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "item_peca_os")
public class ItemPecaOsJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "item_peca_os_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ordem_servico_id", nullable = false)
    private OrdemServicoJpaEntity ordemServico;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "peca_insumo_id", nullable = false)
    private PecaInsumoJpaEntity pecaInsumo;

    @Column(nullable = false)
    private int quantidade;

    @Column(name = "preco_unitario_aplicado", nullable = false, precision = 12, scale = 2)
    private BigDecimal precoUnitarioAplicado;

    public ItemPecaOsJpaEntity() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public OrdemServicoJpaEntity getOrdemServico() { return ordemServico; }
    public void setOrdemServico(OrdemServicoJpaEntity ordemServico) { this.ordemServico = ordemServico; }
    public PecaInsumoJpaEntity getPecaInsumo() { return pecaInsumo; }
    public void setPecaInsumo(PecaInsumoJpaEntity pecaInsumo) { this.pecaInsumo = pecaInsumo; }
    public int getQuantidade() { return quantidade; }
    public void setQuantidade(int quantidade) { this.quantidade = quantidade; }
    public BigDecimal getPrecoUnitarioAplicado() { return precoUnitarioAplicado; }
    public void setPrecoUnitarioAplicado(BigDecimal precoUnitarioAplicado) { this.precoUnitarioAplicado = precoUnitarioAplicado; }
}
