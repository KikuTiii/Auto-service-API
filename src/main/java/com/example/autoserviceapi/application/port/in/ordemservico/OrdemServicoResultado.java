package com.example.autoserviceapi.application.port.in.ordemservico;

import com.example.autoserviceapi.domain.enums.StatusOrdemServico;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrdemServicoResultado(
        Long ordemServicoId,
        Long clienteId,
        Long veiculoId,
        StatusOrdemServico status,
        Instant dataSolicitacao,
        Instant inicioExecucao,
        Instant fimExecucao,
        Instant dataEntrega,
        BigDecimal valorTotal,
        List<ServicoResultado> servicos,
        List<PecaResultado> pecasInsumos
) {
    public OrdemServicoResultado {
        servicos = List.copyOf(servicos);
        pecasInsumos = List.copyOf(pecasInsumos);
    }

    public record ServicoResultado(
            Long servicoId,
            String nome,
            BigDecimal precoUnitarioAplicado,
            Integer duracaoExecucaoMinutos
    ) {
    }

    public record PecaResultado(
            Long pecaInsumoId,
            String nome,
            Integer quantidade,
            BigDecimal precoUnitarioAplicado,
            BigDecimal subtotal
    ) {
    }
}
