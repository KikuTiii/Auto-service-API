package com.example.autoserviceapi.application.usecase;

import com.example.autoserviceapi.application.port.in.cliente.ClienteResumo;
import com.example.autoserviceapi.application.port.in.cliente.ListarClientesUseCase;
import com.example.autoserviceapi.application.port.out.cliente.ListarClientesAtivosPort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ListarClientesUseCaseImpl implements ListarClientesUseCase {

    private final ListarClientesAtivosPort listarClientesAtivosPort;

    public ListarClientesUseCaseImpl(ListarClientesAtivosPort listarClientesAtivosPort) {
        this.listarClientesAtivosPort = listarClientesAtivosPort;
    }

    @Override
    public List<ClienteResumo> listarClientes() {
        return listarClientesAtivosPort.listarClientesAtivosPorIdCrescente().stream()
                .map(cliente -> new ClienteResumo(
                        cliente.getId(),
                        cliente.getNome(),
                        cliente.getTipoDocumento()
                ))
                .toList();
    }
}
