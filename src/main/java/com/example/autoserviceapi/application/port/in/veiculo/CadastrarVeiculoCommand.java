package com.example.autoserviceapi.application.port.in.veiculo;

public record CadastrarVeiculoCommand(
        Long clienteId,
        String placa,
        String marca,
        String modelo,
        Integer ano
) {
}
