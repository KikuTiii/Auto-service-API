package com.example.autoserviceapi.application.port.in.veiculo;

public record AtualizarVeiculoCommand(
        Long veiculoId,
        String placa,
        String marca,
        String modelo,
        Integer ano
) {
}
