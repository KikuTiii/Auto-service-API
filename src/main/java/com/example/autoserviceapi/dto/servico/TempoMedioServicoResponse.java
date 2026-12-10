package com.example.autoserviceapi.dto.servico;

public record TempoMedioServicoResponse(
        Long servicoId,
        String nomeServico,
        Double tempoMedioMinutos,
        Long quantidadeExecucoes
) {}
