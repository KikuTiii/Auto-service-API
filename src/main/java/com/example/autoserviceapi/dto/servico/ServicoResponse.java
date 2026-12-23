package com.example.autoserviceapi.dto.servico;

import java.math.BigDecimal;

public record ServicoResponse(
        Long servicoId,
        String nome,
        BigDecimal precoAtual
) {
}
