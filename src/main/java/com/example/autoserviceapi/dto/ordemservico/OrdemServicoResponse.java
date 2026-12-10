package com.example.autoserviceapi.dto.ordemservico;

import com.example.autoserviceapi.domain.ItemServicoOs;
import com.example.autoserviceapi.domain.ItemPecaOs;
import com.example.autoserviceapi.domain.OrdemServico;
import com.example.autoserviceapi.domain.enums.StatusOrdemServico;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrdemServicoResponse(
        Long ordemServicoId,
        Long clienteId,
        Long veiculoId,
        StatusOrdemServico status,
        Instant dataSolicitacao,
        Instant inicioExecucao,
        Instant fimExecucao,
        Instant dataEntrega,
        BigDecimal valorTotal,
        List<ItemServicoResponse> servicos,
        List<ItemPecaResponse> pecasInsumos
) {
    public static OrdemServicoResponse fromEntity(
            OrdemServico ordem,
            List<ItemServicoOs> itens,
            List<ItemPecaOs> itensPeca
    ) {
        BigDecimal valorServicos = itens.stream()
                .map(ItemServicoOs::getPrecoUnitarioAplicado)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal valorPecas = itensPeca.stream()
                .map(item -> item.getPrecoUnitarioAplicado().multiply(BigDecimal.valueOf(item.getQuantidade())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new OrdemServicoResponse(
                ordem.getId(),
                ordem.getCliente().getId(),
                ordem.getVeiculo().getId(),
                ordem.getStatus(),
                ordem.getDataSolicitacao(),
                ordem.getInicioExecucao(),
                ordem.getFimExecucao(),
                ordem.getDataEntrega(),
                valorServicos.add(valorPecas),
                itens.stream()
                        .map(item -> new ItemServicoResponse(
                                item.getServico().getId(),
                                item.getServico().getNome(),
                                item.getPrecoUnitarioAplicado(),
                                item.getDuracaoExecucaoMinutos()))
                        .toList(),
                itensPeca.stream()
                        .map(item -> new ItemPecaResponse(
                                item.getPecaInsumo().getId(),
                                item.getPecaInsumo().getNome(),
                                item.getQuantidade(),
                                item.getPrecoUnitarioAplicado(),
                                item.getPrecoUnitarioAplicado().multiply(BigDecimal.valueOf(item.getQuantidade()))))
                        .toList()
        );
    }

    public record ItemServicoResponse(
            Long servicoId,
            String nome,
            BigDecimal precoUnitarioAplicado,
            Integer duracaoExecucaoMinutos
    ) {
    }

    public record ItemPecaResponse(
            Long pecaInsumoId,
            String nome,
            Integer quantidade,
            BigDecimal precoUnitarioAplicado,
            BigDecimal subtotal
    ) {
    }
}
