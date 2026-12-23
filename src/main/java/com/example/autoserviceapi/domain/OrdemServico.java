package com.example.autoserviceapi.domain;

import com.example.autoserviceapi.domain.enums.StatusOrdemServico;
import com.example.autoserviceapi.exception.TransicaoOrdemServicoInvalidaException;

import java.time.Instant;
import java.util.Objects;
import java.util.ArrayList;
import java.util.List;

public class OrdemServico {

    private Long id;

    private Cliente cliente;

    private Veiculo veiculo;

    private StatusOrdemServico status;

    private Instant dataSolicitacao;

    private Instant inicioExecucao;

    private Instant fimExecucao;

    private Instant dataEntrega;

    private List<ItemPecaOs> itensPeca = new ArrayList<>();

    public OrdemServico() {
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

    public static OrdemServico reconstituir(
            Long id,
            Cliente cliente,
            Veiculo veiculo,
            StatusOrdemServico status,
            Instant dataSolicitacao,
            Instant inicioExecucao,
            Instant fimExecucao,
            Instant dataEntrega
    ) {
        OrdemServico ordem = new OrdemServico();
        ordem.id = id;
        ordem.cliente = cliente;
        ordem.veiculo = veiculo;
        ordem.status = status;
        ordem.dataSolicitacao = dataSolicitacao;
        ordem.inicioExecucao = inicioExecucao;
        ordem.fimExecucao = fimExecucao;
        ordem.dataEntrega = dataEntrega;
        return ordem;
    }

    public void restaurarItensPeca(List<ItemPecaOs> itens) {
        this.itensPeca = new ArrayList<>(itens);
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
