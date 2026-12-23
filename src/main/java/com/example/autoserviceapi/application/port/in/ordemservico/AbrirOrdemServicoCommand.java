package com.example.autoserviceapi.application.port.in.ordemservico;

import com.example.autoserviceapi.domain.enums.TipoDocumento;

import java.util.List;

public record AbrirOrdemServicoCommand(
        TipoDocumento tipoDocumento,
        String documento,
        Long veiculoId,
        List<Long> servicoIds
) {
    public AbrirOrdemServicoCommand {
        servicoIds = List.copyOf(servicoIds);
    }
}
