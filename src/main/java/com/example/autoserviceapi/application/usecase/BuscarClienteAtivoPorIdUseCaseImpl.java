package com.example.autoserviceapi.application.usecase;

import com.example.autoserviceapi.application.port.in.BuscarClientePorIdUseCase;
import com.example.autoserviceapi.application.port.in.ClienteEncontrado;
import com.example.autoserviceapi.application.port.out.BuscarClienteAtivoPorIdPort;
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
