package com.example.autoserviceapi.application.usecase;

import com.example.autoserviceapi.application.port.in.cliente.BuscarClienteAtivoPorDocumentoUseCase;
import com.example.autoserviceapi.application.port.in.cliente.BuscarClientePorDocumentoCommand;
import com.example.autoserviceapi.application.port.out.cliente.BuscarClienteAtivoPorDocumentoPort;
import com.example.autoserviceapi.domain.ValidadorDocumentoCliente;
import com.example.autoserviceapi.exception.ClienteNaoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BuscarClienteAtivoPorDocumentoUseCaseImpl implements BuscarClienteAtivoPorDocumentoUseCase {

    private final BuscarClienteAtivoPorDocumentoPort buscarClienteAtivoPorDocumentoPort;

    public BuscarClienteAtivoPorDocumentoUseCaseImpl(
            BuscarClienteAtivoPorDocumentoPort buscarClienteAtivoPorDocumentoPort
    ) {
        this.buscarClienteAtivoPorDocumentoPort = buscarClienteAtivoPorDocumentoPort;
    }

    @Override
    @Transactional(readOnly = true)
    public Long buscarClienteId(BuscarClientePorDocumentoCommand command) {
        String documento = ValidadorDocumentoCliente.normalizarEValidar(
                command.tipoDocumento(), command.documento());

        return buscarClienteAtivoPorDocumentoPort
                .buscarAtivoPorDocumento(command.tipoDocumento(), documento)
                .map(cliente -> cliente.getId())
                .orElseThrow(() -> new ClienteNaoEncontradoException(
                        "Cliente ativo não encontrado para o documento informado."));
    }
}
