package com.example.autoserviceapi.adapter.out.persistence.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "item_servico_os")
public class ItemServicoOsJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "item_servico_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ordem_servico_id", nullable = false)
    private OrdemServicoJpaEntity ordemServico;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "servico_id", nullable = false)
    private ServicoJpaEntity servico;

    @Column(name = "preco_unitario_aplicado", nullable = false, precision = 12, scale = 2)
    private BigDecimal precoUnitarioAplicado;

    @Column(name = "duracao_execucao_minutos")
    private Integer duracaoExecucaoMinutos;

    public ItemServicoOsJpaEntity() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public OrdemServicoJpaEntity getOrdemServico() { return ordemServico; }
    public void setOrdemServico(OrdemServicoJpaEntity ordemServico) { this.ordemServico = ordemServico; }
    public ServicoJpaEntity getServico() { return servico; }
    public void setServico(ServicoJpaEntity servico) { this.servico = servico; }
    public BigDecimal getPrecoUnitarioAplicado() { return precoUnitarioAplicado; }
    public void setPrecoUnitarioAplicado(BigDecimal precoUnitarioAplicado) { this.precoUnitarioAplicado = precoUnitarioAplicado; }
    public Integer getDuracaoExecucaoMinutos() { return duracaoExecucaoMinutos; }
    public void setDuracaoExecucaoMinutos(Integer duracaoExecucaoMinutos) { this.duracaoExecucaoMinutos = duracaoExecucaoMinutos; }
}
