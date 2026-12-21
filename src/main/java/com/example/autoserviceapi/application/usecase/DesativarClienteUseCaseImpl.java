package com.example.autoserviceapi.application.usecase;

import com.example.autoserviceapi.application.port.in.cliente.DesativarClienteUseCase;
import com.example.autoserviceapi.application.port.out.cliente.BuscarClienteParaDesativacaoPort;
import com.example.autoserviceapi.domain.Cliente;
import com.example.autoserviceapi.exception.ClienteNaoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DesativarClienteUseCaseImpl implements DesativarClienteUseCase {

    private final BuscarClienteParaDesativacaoPort buscarClienteParaDesativacaoPort;

    public DesativarClienteUseCaseImpl(BuscarClienteParaDesativacaoPort buscarClienteParaDesativacaoPort) {
        this.buscarClienteParaDesativacaoPort = buscarClienteParaDesativacaoPort;
    }

    @Override
    @Transactional
    public void desativar(Long clienteId) {
        Cliente cliente = buscarClienteParaDesativacaoPort.buscarParaDesativacao(clienteId)
                .orElseThrow(() -> new ClienteNaoEncontradoException(clienteId));
        cliente.desativar();
    }
}
