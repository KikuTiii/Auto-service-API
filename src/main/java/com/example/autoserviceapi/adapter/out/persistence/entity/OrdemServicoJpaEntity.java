package com.example.autoserviceapi.adapter.out.persistence.entity;

import com.example.autoserviceapi.domain.enums.StatusOrdemServico;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ordem_servico")
public class OrdemServicoJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ordem_servico_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private ClienteJpaEntity cliente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "veiculo_id", nullable = false)
    private VeiculoJpaEntity veiculo;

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

    @OneToMany(mappedBy = "ordemServico", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemPecaOsJpaEntity> itensPeca = new ArrayList<>();

    public OrdemServicoJpaEntity() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public ClienteJpaEntity getCliente() { return cliente; }
    public void setCliente(ClienteJpaEntity cliente) { this.cliente = cliente; }
    public VeiculoJpaEntity getVeiculo() { return veiculo; }
    public void setVeiculo(VeiculoJpaEntity veiculo) { this.veiculo = veiculo; }
    public StatusOrdemServico getStatus() { return status; }
    public void setStatus(StatusOrdemServico status) { this.status = status; }
    public Instant getDataSolicitacao() { return dataSolicitacao; }
    public void setDataSolicitacao(Instant dataSolicitacao) { this.dataSolicitacao = dataSolicitacao; }
    public Instant getInicioExecucao() { return inicioExecucao; }
    public void setInicioExecucao(Instant inicioExecucao) { this.inicioExecucao = inicioExecucao; }
    public Instant getFimExecucao() { return fimExecucao; }
    public void setFimExecucao(Instant fimExecucao) { this.fimExecucao = fimExecucao; }
    public Instant getDataEntrega() { return dataEntrega; }
    public void setDataEntrega(Instant dataEntrega) { this.dataEntrega = dataEntrega; }
    public List<ItemPecaOsJpaEntity> getItensPeca() { return itensPeca; }
    public void setItensPeca(List<ItemPecaOsJpaEntity> itensPeca) { this.itensPeca = itensPeca; }
}
