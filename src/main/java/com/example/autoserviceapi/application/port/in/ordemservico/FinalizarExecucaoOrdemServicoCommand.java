package com.example.autoserviceapi.application.port.in.ordemservico;

import java.util.List;

public record FinalizarExecucaoOrdemServicoCommand(
        Long ordemServicoId,
        List<DuracaoServico> servicos
) {
    public FinalizarExecucaoOrdemServicoCommand {
        servicos = List.copyOf(servicos);
    }

    public record DuracaoServico(Long itemServicoId, Integer duracaoMinutos) {
    }
}
