package com.example.autoserviceapi.application.usecase;

import com.example.autoserviceapi.application.port.in.cliente.BuscarClientePorIdUseCase;
import com.example.autoserviceapi.application.port.in.cliente.ClienteEncontrado;
import com.example.autoserviceapi.application.port.out.cliente.BuscarClienteAtivoPorIdPort;
import com.example.autoserviceapi.exception.ClienteNaoEncontradoException;
import org.springframework.stereotype.Service;

@Service
public class BuscarClienteAtivoPorIdUseCaseImpl implements BuscarClientePorIdUseCase {

    private final BuscarClienteAtivoPorIdPort buscarClienteAtivoPorIdPort;

    public BuscarClienteAtivoPorIdUseCaseImpl(BuscarClienteAtivoPorIdPort buscarClienteAtivoPorIdPort) {
        this.buscarClienteAtivoPorIdPort = buscarClienteAtivoPorIdPort;
    }

    @Override
    public ClienteEncontrado buscarClientePorId(Long id) {
        return buscarClienteAtivoPorIdPort.buscarAtivoPorId(id)
                .map(cliente -> new ClienteEncontrado(
                        cliente.getId(),
                        cliente.getNome(),
                        cliente.getTipoDocumento()
                ))
                .orElseThrow(() -> new ClienteNaoEncontradoException(id));
    }
}
