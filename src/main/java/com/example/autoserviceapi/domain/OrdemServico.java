package com.example.autoserviceapi.domain;

import com.example.autoserviceapi.domain.enums.StatusOrdemServico;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "ordem_servico")
public class OrdemServico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ordem_servico_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "veiculo_id", nullable = false)
    private Veiculo veiculo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private StatusOrdemServico status;

    @Column(name = "data_solicitacao", nullable = false)
    private Instant dataSolicitacao;

    @Column(name = "inicio_execucao")
    private Instant inicioExecucao;

    @Column(name = "fim_execucao")
    private Instant fimExecucao;

    @Column(name = "data_entrega")
    private Instant dataEntrega;

    protected OrdemServico() {
    }

    public OrdemServico(Veiculo veiculo) {
        this.veiculo = Objects.requireNonNull(veiculo, "Informe o veículo.");
        this.cliente = Objects.requireNonNull(veiculo.getCliente(), "O veículo precisa ter um cliente.");
        this.status = StatusOrdemServico.RECEBIDA;
        this.dataSolicitacao = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Veiculo getVeiculo() {
        return veiculo;
    }

    public StatusOrdemServico getStatus() {
        return status;
    }

    public Instant getDataSolicitacao() {
        return dataSolicitacao;
    }

    public Instant getInicioExecucao() {
        return inicioExecucao;
    }

    public Instant getFimExecucao() {
        return fimExecucao;
    }

    public Instant getDataEntrega() {
        return dataEntrega;
    }
}
