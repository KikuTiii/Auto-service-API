package com.example.autoserviceapi.application.usecase;

import com.example.autoserviceapi.application.port.in.veiculo.ListarVeiculosUseCase;
import com.example.autoserviceapi.application.port.in.veiculo.VeiculoResumo;
import com.example.autoserviceapi.application.port.out.veiculo.ListarVeiculosPort;

import java.util.List;

public class ListarVeiculosUseCaseImpl implements ListarVeiculosUseCase {

    private final ListarVeiculosPort listarVeiculosPort;

    public ListarVeiculosUseCaseImpl(ListarVeiculosPort listarVeiculosPort) {
        this.listarVeiculosPort = listarVeiculosPort;
    }

    @Override
    public List<VeiculoResumo> listarVeiculos() {
        return listarVeiculosPort.listarPorIdCrescente().stream()
                .map(veiculo -> new VeiculoResumo(
                        veiculo.getId(),
                        veiculo.getCliente().getId(),
                        veiculo.getPlaca(),
                        veiculo.getMarca(),
                        veiculo.getModelo(),
                        veiculo.getAno()
                ))
                .toList();
    }
}
