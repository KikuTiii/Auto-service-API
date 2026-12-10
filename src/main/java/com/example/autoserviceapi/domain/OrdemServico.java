package com.example.autoserviceapi.domain;

import com.example.autoserviceapi.domain.enums.StatusOrdemServico;
import com.example.autoserviceapi.exception.TransicaoOrdemServicoInvalidaException;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.Objects;
import java.util.ArrayList;
import java.util.List;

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

    @OneToMany(mappedBy = "ordemServico", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemPecaOs> itensPeca = new ArrayList<>();

    protected OrdemServico() {
    }

    public void iniciarDiagnostico() {
        if (status != StatusOrdemServico.RECEBIDA) {
            throw new TransicaoOrdemServicoInvalidaException(
                    "O diagnóstico só pode ser iniciado quando a OS está RECEBIDA. Status atual: " + status
            );
        }

        this.status = StatusOrdemServico.EM_DIAGNOSTICO;
    }

    public void concluirDiagnostico() {
        if (status != StatusOrdemServico.EM_DIAGNOSTICO) {
            throw new TransicaoOrdemServicoInvalidaException(
                    "O diagnóstico só pode ser concluído quando a OS está EM_DIAGNOSTICO. Status atual: " + status
            );
        }
        this.status = StatusOrdemServico.AGUARDANDO_APROVACAO;
    }

    public void aprovarOrcamento() {
        validarPodeAprovarOrcamento();
        this.status = StatusOrdemServico.EM_EXECUCAO;
        this.inicioExecucao = Instant.now();
    }

    public void validarPodeAprovarOrcamento() {
        if (status != StatusOrdemServico.AGUARDANDO_APROVACAO) {
            throw new TransicaoOrdemServicoInvalidaException(
                    "O orçamento só pode ser aprovado quando a OS está AGUARDANDO_APROVACAO. Status atual: " + status
            );
        }
    }

    public void rejeitarOrcamento() {
        if (status != StatusOrdemServico.AGUARDANDO_APROVACAO) {
            throw new TransicaoOrdemServicoInvalidaException(
                    "O orçamento só pode ser rejeitado quando a OS está AGUARDANDO_APROVACAO. Status atual: " + status
            );
        }
        this.status = StatusOrdemServico.REJEITADA;
    }

    public void finalizarExecucao() {
        validarPodeFinalizarExecucao();
        this.status = StatusOrdemServico.FINALIZADA;
        this.fimExecucao = Instant.now();
    }

    public void validarPodeFinalizarExecucao() {
        if (status != StatusOrdemServico.EM_EXECUCAO) {
            throw new TransicaoOrdemServicoInvalidaException(
                    "A execução só pode ser finalizada quando a OS está EM_EXECUCAO. Status atual: " + status
            );
        }
    }

    public void registrarEntrega() {
        if (status != StatusOrdemServico.FINALIZADA) {
            throw new TransicaoOrdemServicoInvalidaException(
                    "A OS só pode ser entregue quando está FINALIZADA. Status atual: " + status
            );
        }
        this.status = StatusOrdemServico.ENTREGUE;
        this.dataEntrega = Instant.now();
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

    public List<ItemPecaOs> getItensPeca() {
        return List.copyOf(itensPeca);
    }

    public void adicionarPeca(PecaInsumo pecaInsumo, int quantidade) {
        if (status != StatusOrdemServico.EM_DIAGNOSTICO) {
            throw new TransicaoOrdemServicoInvalidaException(
                    "Só é possível adicionar peças ou insumos quando a OS está EM_DIAGNOSTICO. Status atual: " + status
            );
        }
        boolean jaIncluida = itensPeca.stream()
                .anyMatch(item -> item.getPecaInsumo().getId().equals(pecaInsumo.getId()));
        if (jaIncluida) {
            throw new TransicaoOrdemServicoInvalidaException(
                    "A peça ou insumo já está incluída na OS. Atualize a quantidade no mesmo item."
            );
        }
        itensPeca.add(new ItemPecaOs(this, pecaInsumo, quantidade));
    }
}
