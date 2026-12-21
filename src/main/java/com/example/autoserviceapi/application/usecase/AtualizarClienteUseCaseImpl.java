package com.example.autoserviceapi.application.usecase;

import com.example.autoserviceapi.application.port.in.cliente.AtualizarClienteCommand;
import com.example.autoserviceapi.application.port.in.cliente.AtualizarClienteUseCase;
import com.example.autoserviceapi.application.port.in.cliente.ClienteAtualizado;
import com.example.autoserviceapi.application.port.out.cliente.BuscarClienteParaAtualizacaoPort;
import com.example.autoserviceapi.domain.Cliente;
import com.example.autoserviceapi.exception.ClienteNaoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AtualizarClienteUseCaseImpl implements AtualizarClienteUseCase {

    private final BuscarClienteParaAtualizacaoPort buscarClienteParaAtualizacaoPort;

    public AtualizarClienteUseCaseImpl(BuscarClienteParaAtualizacaoPort buscarClienteParaAtualizacaoPort) {
        this.buscarClienteParaAtualizacaoPort = buscarClienteParaAtualizacaoPort;
    }

    @Override
    @Transactional
    public ClienteAtualizado atualizar(AtualizarClienteCommand command) {
        Cliente cliente = buscarClienteParaAtualizacaoPort.buscarParaAtualizacao(command.clienteId())
                .filter(Cliente::isAtivo)
                .orElseThrow(() -> new ClienteNaoEncontradoException(command.clienteId()));

        cliente.setNome(command.nome().strip());

        return new ClienteAtualizado(
                cliente.getId(),
                cliente.getNome(),
                cliente.getTipoDocumento()
        );
    }
}
