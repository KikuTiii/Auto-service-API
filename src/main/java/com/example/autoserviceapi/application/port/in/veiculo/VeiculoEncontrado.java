package com.example.autoserviceapi.application.port.in.veiculo;

public record VeiculoEncontrado(
        Long veiculoId,
        Long clienteId,
        String placa,
        String marca,
        String modelo,
        Integer ano
) {
}
