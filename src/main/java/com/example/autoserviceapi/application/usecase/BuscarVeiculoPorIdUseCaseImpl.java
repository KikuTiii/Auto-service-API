package com.example.autoserviceapi.application.usecase;

import com.example.autoserviceapi.application.port.in.veiculo.BuscarVeiculoPorIdUseCase;
import com.example.autoserviceapi.application.port.in.veiculo.VeiculoEncontrado;
import com.example.autoserviceapi.application.port.out.veiculo.BuscarVeiculoPorIdPort;
import com.example.autoserviceapi.domain.Veiculo;
import com.example.autoserviceapi.exception.VeiculoNaoEncontradoException;

public class BuscarVeiculoPorIdUseCaseImpl implements BuscarVeiculoPorIdUseCase {

    private final BuscarVeiculoPorIdPort buscarVeiculoPorIdPort;

    public BuscarVeiculoPorIdUseCaseImpl(BuscarVeiculoPorIdPort buscarVeiculoPorIdPort) {
        this.buscarVeiculoPorIdPort = buscarVeiculoPorIdPort;
    }

    @Override
    public VeiculoEncontrado buscarVeiculoPorId(Long id) {
        return buscarVeiculoPorIdPort.buscarPorId(id)
                .map(this::paraVeiculoEncontrado)
                .orElseThrow(() -> new VeiculoNaoEncontradoException(id));
    }

    private VeiculoEncontrado paraVeiculoEncontrado(Veiculo veiculo) {
        return new VeiculoEncontrado(
                veiculo.getId(),
                veiculo.getCliente().getId(),
                veiculo.getPlaca(),
                veiculo.getMarca(),
                veiculo.getModelo(),
                veiculo.getAno()
        );
    }
}
