package com.example.autoserviceapi.domain;

import java.math.BigDecimal;
import java.util.Objects;

public class ItemServicoOs {

    private Long id;

    private OrdemServico ordemServico;

    private Servico servico;

    private BigDecimal precoUnitarioAplicado;

    private Integer duracaoExecucaoMinutos;

    public ItemServicoOs() {
    }

    public ItemServicoOs(OrdemServico ordemServico, Servico servico) {
        this.ordemServico = Objects.requireNonNull(ordemServico);
        this.servico = Objects.requireNonNull(servico);
        this.precoUnitarioAplicado = Objects.requireNonNull(servico.getPrecoAtual());
    }

    public static ItemServicoOs reconstituir(
            Long id,
            OrdemServico ordemServico,
            Servico servico,
            BigDecimal precoUnitarioAplicado,
            Integer duracaoExecucaoMinutos
    ) {
        ItemServicoOs item = new ItemServicoOs();
        item.id = id;
        item.ordemServico = ordemServico;
        item.servico = servico;
        item.precoUnitarioAplicado = precoUnitarioAplicado;
        item.duracaoExecucaoMinutos = duracaoExecucaoMinutos;
        return item;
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

    public Integer getDuracaoExecucaoMinutos() {
        return duracaoExecucaoMinutos;
    }

    public void registrarDuracaoExecucao(int duracaoMinutos) {
        if (duracaoMinutos <= 0) throw new IllegalArgumentException("A duração deve ser maior que zero.");
        if (duracaoExecucaoMinutos != null) throw new IllegalStateException("A duração já foi registrada.");
        this.duracaoExecucaoMinutos = duracaoMinutos;
    }
}
