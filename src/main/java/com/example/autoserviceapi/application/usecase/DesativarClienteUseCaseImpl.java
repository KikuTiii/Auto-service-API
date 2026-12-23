package com.example.autoserviceapi.application.usecase;

import com.example.autoserviceapi.application.port.in.cliente.DesativarClienteUseCase;
import com.example.autoserviceapi.application.port.out.cliente.ClienteCadastroPort;
import com.example.autoserviceapi.application.port.out.cliente.BuscarClienteParaDesativacaoPort;
import com.example.autoserviceapi.domain.Cliente;
import com.example.autoserviceapi.exception.ClienteNaoEncontradoException;

public class DesativarClienteUseCaseImpl implements DesativarClienteUseCase {

    private final BuscarClienteParaDesativacaoPort buscarClienteParaDesativacaoPort;
    private final ClienteCadastroPort clienteCadastroPort;

    public DesativarClienteUseCaseImpl(
            BuscarClienteParaDesativacaoPort buscarClienteParaDesativacaoPort,
            ClienteCadastroPort clienteCadastroPort
    ) {
        this.buscarClienteParaDesativacaoPort = buscarClienteParaDesativacaoPort;
        this.clienteCadastroPort = clienteCadastroPort;
    }

    @Override
    public void desativar(Long clienteId) {
        Cliente cliente = buscarClienteParaDesativacaoPort.buscarParaDesativacao(clienteId)
                .orElseThrow(() -> new ClienteNaoEncontradoException(clienteId));
        cliente.desativar();
        clienteCadastroPort.salvarCliente(cliente);
    }
}
