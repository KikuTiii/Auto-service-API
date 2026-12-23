package com.example.autoserviceapi.application.usecase;

import com.example.autoserviceapi.application.port.in.veiculo.DeletarVeiculoUseCase;
import com.example.autoserviceapi.application.port.out.veiculo.BuscarVeiculoPorIdPort;
import com.example.autoserviceapi.application.port.out.veiculo.DeletarVeiculoPort;
import com.example.autoserviceapi.application.port.out.veiculo.VerificarVeiculoVinculadoAOrdemPort;
import com.example.autoserviceapi.domain.Veiculo;
import com.example.autoserviceapi.exception.VeiculoNaoEncontradoException;
import com.example.autoserviceapi.exception.VeiculoVinculadoAOrdemException;

public class DeletarVeiculoUseCaseImpl implements DeletarVeiculoUseCase {

    private final BuscarVeiculoPorIdPort buscarVeiculoPorIdPort;
    private final VerificarVeiculoVinculadoAOrdemPort verificarVeiculoVinculadoAOrdemPort;
    private final DeletarVeiculoPort deletarVeiculoPort;

    public DeletarVeiculoUseCaseImpl(
            BuscarVeiculoPorIdPort buscarVeiculoPorIdPort,
            VerificarVeiculoVinculadoAOrdemPort verificarVeiculoVinculadoAOrdemPort,
            DeletarVeiculoPort deletarVeiculoPort
    ) {
        this.buscarVeiculoPorIdPort = buscarVeiculoPorIdPort;
        this.verificarVeiculoVinculadoAOrdemPort = verificarVeiculoVinculadoAOrdemPort;
        this.deletarVeiculoPort = deletarVeiculoPort;
    }

    @Override
    public void deletar(Long veiculoId) {
        Veiculo veiculo = buscarVeiculoPorIdPort.buscarPorId(veiculoId)
                .orElseThrow(() -> new VeiculoNaoEncontradoException(veiculoId));
        if (verificarVeiculoVinculadoAOrdemPort.possuiOrdemServico(veiculoId)) {
            throw new VeiculoVinculadoAOrdemException(
                    "O veículo possui ordens de serviço vinculadas.");
        }
        deletarVeiculoPort.deletar(veiculo);
    }
}
