package com.example.autoserviceapi.dto.veiculo;

import com.example.autoserviceapi.domain.Veiculo;

public record VeiculoResponse(
        Long veiculoId,
        Long clienteId,
        String placa,
        String marca,
        String modelo,
        Integer ano
) {
    public static VeiculoResponse fromEntity(Veiculo veiculo) {
        return new VeiculoResponse(
                veiculo.getId(),
                veiculo.getCliente().getId(),
                veiculo.getPlaca(),
                veiculo.getMarca(),
                veiculo.getModelo(),
                veiculo.getAno()
        );
    }
}
