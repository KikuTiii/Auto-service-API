package com.example.autoserviceapi.application.usecase;

import com.example.autoserviceapi.application.port.in.cliente.AtualizarClienteCommand;
import com.example.autoserviceapi.application.port.in.cliente.AtualizarClienteUseCase;
import com.example.autoserviceapi.application.port.in.cliente.ClienteAtualizado;
import com.example.autoserviceapi.application.port.out.cliente.ClienteCadastroPort;
import com.example.autoserviceapi.application.port.out.cliente.BuscarClienteParaAtualizacaoPort;
import com.example.autoserviceapi.domain.Cliente;
import com.example.autoserviceapi.exception.ClienteNaoEncontradoException;

public class AtualizarClienteUseCaseImpl implements AtualizarClienteUseCase {

    private final BuscarClienteParaAtualizacaoPort buscarClienteParaAtualizacaoPort;
    private final ClienteCadastroPort clienteCadastroPort;

    public AtualizarClienteUseCaseImpl(
            BuscarClienteParaAtualizacaoPort buscarClienteParaAtualizacaoPort,
            ClienteCadastroPort clienteCadastroPort
    ) {
        this.buscarClienteParaAtualizacaoPort = buscarClienteParaAtualizacaoPort;
        this.clienteCadastroPort = clienteCadastroPort;
    }

    @Override
    public ClienteAtualizado atualizar(AtualizarClienteCommand command) {
        Cliente cliente = buscarClienteParaAtualizacaoPort.buscarParaAtualizacao(command.clienteId())
                .filter(Cliente::isAtivo)
                .orElseThrow(() -> new ClienteNaoEncontradoException(command.clienteId()));

        cliente.setNome(command.nome().strip());
        cliente = clienteCadastroPort.salvarCliente(cliente);

        return new ClienteAtualizado(
                cliente.getId(),
                cliente.getNome(),
                cliente.getTipoDocumento()
        );
    }
}
