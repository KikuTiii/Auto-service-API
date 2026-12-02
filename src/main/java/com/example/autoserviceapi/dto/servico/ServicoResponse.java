package com.example.autoserviceapi.dto.servico;

import com.example.autoserviceapi.domain.Servico;

import java.math.BigDecimal;

public record ServicoResponse(
        Long servicoId,
        String nome,
        BigDecimal precoAtual
) {
    public static ServicoResponse fromEntity(Servico servico){
        return new ServicoResponse(
                servico.getId(),
                servico.getNome(),
                servico.getPrecoAtual()
        );
    }
}
