package com.example.autoserviceapi.application.usecase;

import com.example.autoserviceapi.application.port.in.veiculo.AtualizarVeiculoCommand;
import com.example.autoserviceapi.application.port.in.veiculo.AtualizarVeiculoUseCase;
import com.example.autoserviceapi.application.port.in.veiculo.VeiculoAtualizado;
import com.example.autoserviceapi.application.port.out.veiculo.AtualizarVeiculoPort;
import com.example.autoserviceapi.application.port.out.veiculo.BuscarVeiculoPorIdPort;
import com.example.autoserviceapi.application.port.out.veiculo.VeiculoCadastroPort;
import com.example.autoserviceapi.domain.ValidadorPlacaVeiculo;
import com.example.autoserviceapi.domain.Veiculo;
import com.example.autoserviceapi.exception.PlacaDuplicadaException;
import com.example.autoserviceapi.exception.VeiculoNaoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AtualizarVeiculoUseCaseImpl implements AtualizarVeiculoUseCase {

    private final BuscarVeiculoPorIdPort buscarVeiculoPorIdPort;
    private final VeiculoCadastroPort veiculoCadastroPort;
    private final AtualizarVeiculoPort atualizarVeiculoPort;

    public AtualizarVeiculoUseCaseImpl(
            BuscarVeiculoPorIdPort buscarVeiculoPorIdPort,
            VeiculoCadastroPort veiculoCadastroPort,
            AtualizarVeiculoPort atualizarVeiculoPort
    ) {
        this.buscarVeiculoPorIdPort = buscarVeiculoPorIdPort;
        this.veiculoCadastroPort = veiculoCadastroPort;
        this.atualizarVeiculoPort = atualizarVeiculoPort;
    }

    @Override
    @Transactional
    public VeiculoAtualizado atualizar(AtualizarVeiculoCommand command) {
        Veiculo veiculo = buscarVeiculoPorIdPort.buscarPorId(command.veiculoId())
                .orElseThrow(() -> new VeiculoNaoEncontradoException(command.veiculoId()));

        String placa = ValidadorPlacaVeiculo.normalizarPlaca(command.placa());
        if (!placa.equals(veiculo.getPlaca()) && veiculoCadastroPort.existePorPlaca(placa)) {
            throw new PlacaDuplicadaException("Já existe um veículo com essa placa.");
        }

        veiculo.setPlaca(placa);
        veiculo.setMarca(command.marca().strip());
        veiculo.setModelo(command.modelo().strip());
        veiculo.setAno(command.ano());

        Veiculo salvo = atualizarVeiculoPort.salvarAlteracoes(veiculo);
        return new VeiculoAtualizado(
                salvo.getId(),
                salvo.getCliente().getId(),
                salvo.getPlaca(),
                salvo.getMarca(),
                salvo.getModelo(),
                salvo.getAno()
        );
    }
}
