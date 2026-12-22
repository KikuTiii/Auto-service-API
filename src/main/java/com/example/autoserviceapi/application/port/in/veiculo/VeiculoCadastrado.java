package com.example.autoserviceapi.application.port.in.veiculo;

public record VeiculoCadastrado(
        Long veiculoId,
        Long clienteId,
        String placa,
        String marca,
        String modelo,
        Integer ano
) {
}
