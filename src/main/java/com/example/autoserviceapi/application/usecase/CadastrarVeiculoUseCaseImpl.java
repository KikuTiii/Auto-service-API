package com.example.autoserviceapi.application.usecase;

import com.example.autoserviceapi.application.port.in.veiculo.CadastrarVeiculoCommand;
import com.example.autoserviceapi.application.port.in.veiculo.CadastrarVeiculoUseCase;
import com.example.autoserviceapi.application.port.in.veiculo.VeiculoCadastrado;
import com.example.autoserviceapi.application.port.out.cliente.BuscarClienteAtivoPorIdPort;
import com.example.autoserviceapi.application.port.out.veiculo.VeiculoCadastroPort;
import com.example.autoserviceapi.domain.Cliente;
import com.example.autoserviceapi.domain.ValidadorPlacaVeiculo;
import com.example.autoserviceapi.domain.Veiculo;
import com.example.autoserviceapi.exception.ClienteNaoEncontradoException;
import com.example.autoserviceapi.exception.PlacaDuplicadaException;
import org.springframework.stereotype.Service;

@Service
public class CadastrarVeiculoUseCaseImpl implements CadastrarVeiculoUseCase{

    private final VeiculoCadastroPort veiculoCadastroPort;
    private final BuscarClienteAtivoPorIdPort buscarClienteAtivoPorIdPort;

    public CadastrarVeiculoUseCaseImpl(VeiculoCadastroPort veiculoCadastroPort, BuscarClienteAtivoPorIdPort buscarClienteAtivoPorIdPort) {
        this.veiculoCadastroPort = veiculoCadastroPort;
        this.buscarClienteAtivoPorIdPort = buscarClienteAtivoPorIdPort;
    }

    @Override
    public VeiculoCadastrado cadastrar(CadastrarVeiculoCommand command){
        String placa = ValidadorPlacaVeiculo.normalizarPlaca(command.placa());

        Cliente cliente = buscarClienteAtivoPorIdPort
                .buscarAtivoPorId(command.clienteId())
                .orElseThrow(() -> new ClienteNaoEncontradoException(command.clienteId()));

        if (veiculoCadastroPort.existePorPlaca(placa)){
            throw new PlacaDuplicadaException("Já existe um veículo com essa placa.");
        }

        Veiculo veiculo = new Veiculo();
        veiculo.setCliente(cliente);
        veiculo.setPlaca(placa);
        veiculo.setMarca(command.marca().strip());
        veiculo.setModelo(command.modelo().strip());
        veiculo.setAno(command.ano());

        Veiculo veiculoSalvo = veiculoCadastroPort.salvarVeiculo(veiculo);
        return new VeiculoCadastrado(
                veiculoSalvo.getId(),
                veiculoSalvo.getCliente().getId(),
                veiculoSalvo.getPlaca(),
                veiculoSalvo.getMarca(),
                veiculoSalvo.getModelo(),
                veiculoSalvo.getAno()
        );
    }
}
