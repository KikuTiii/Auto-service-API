package com.example.autoserviceapi.application.port.in.servico;

import java.math.BigDecimal;

public record AtualizarServicoCommand(
        Long servicoId,
        String nome,
        BigDecimal precoAtual
) {
}
