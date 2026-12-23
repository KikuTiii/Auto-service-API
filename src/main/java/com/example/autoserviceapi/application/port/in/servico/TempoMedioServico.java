package com.example.autoserviceapi.application.port.in.servico;

public record TempoMedioServico(
        Long servicoId,
        String nomeServico,
        Double tempoMedioMinutos,
        Long quantidadeExecucoes
) {
}
