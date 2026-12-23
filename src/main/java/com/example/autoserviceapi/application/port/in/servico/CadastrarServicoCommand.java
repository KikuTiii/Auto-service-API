package com.example.autoserviceapi.application.port.in.servico;

import java.math.BigDecimal;

public record CadastrarServicoCommand(
        String nome,
        BigDecimal precoAtual
) {
}
