package com.example.autoserviceapi.application.port.in.servico;

import java.math.BigDecimal;

public record ServicoDetalhe(
        Long servicoId,
        String nome,
        BigDecimal precoAtual
) {
}
