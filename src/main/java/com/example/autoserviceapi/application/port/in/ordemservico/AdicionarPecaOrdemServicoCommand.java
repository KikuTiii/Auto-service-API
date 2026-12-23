package com.example.autoserviceapi.application.port.in.ordemservico;

public record AdicionarPecaOrdemServicoCommand(
        Long ordemServicoId,
        Long pecaInsumoId,
        Integer quantidade
) {
}
