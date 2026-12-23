package com.example.autoserviceapi.dto.ordemservico;

import com.example.autoserviceapi.application.port.in.ordemservico.OrdemServicoResultado;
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
    public static OrdemServicoResponse fromResultado(OrdemServicoResultado resultado) {
        return new OrdemServicoResponse(
                resultado.ordemServicoId(),
                resultado.clienteId(),
                resultado.veiculoId(),
                resultado.status(),
                resultado.dataSolicitacao(),
                resultado.inicioExecucao(),
                resultado.fimExecucao(),
                resultado.dataEntrega(),
                resultado.valorTotal(),
                resultado.servicos().stream()
                        .map(item -> new ItemServicoResponse(
                                item.servicoId(),
                                item.nome(),
                                item.precoUnitarioAplicado(),
                                item.duracaoExecucaoMinutos()))
                        .toList(),
                resultado.pecasInsumos().stream()
                        .map(item -> new ItemPecaResponse(
                                item.pecaInsumoId(),
                                item.nome(),
                                item.quantidade(),
                                item.precoUnitarioAplicado(),
                                item.subtotal()))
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
