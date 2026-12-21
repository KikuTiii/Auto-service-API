package com.example.autoserviceapi.application.usecase;

import com.example.autoserviceapi.application.port.in.cliente.CadastrarClienteCommand;
import com.example.autoserviceapi.application.port.in.cliente.CadastrarClienteUseCase;
import com.example.autoserviceapi.application.port.in.cliente.ClienteCadastrado;
import com.example.autoserviceapi.application.port.out.cliente.ClienteCadastroPort;
import com.example.autoserviceapi.domain.Cliente;
import com.example.autoserviceapi.domain.ValidadorDocumentoCliente;
import com.example.autoserviceapi.domain.enums.TipoDocumento;
import com.example.autoserviceapi.exception.DocumentoDuplicadoException;
import org.springframework.stereotype.Service;

@Service
public class CadastrarClienteUseCaseImpl implements CadastrarClienteUseCase {

    private final ClienteCadastroPort clienteCadastroPort;

    public CadastrarClienteUseCaseImpl(ClienteCadastroPort clienteCadastroPort) {
        this.clienteCadastroPort = clienteCadastroPort;
    }

    @Override
    public ClienteCadastrado cadastrar(CadastrarClienteCommand command) {
        String nome = command.nome().strip();
        TipoDocumento tipoDocumento = command.tipoDocumento();
        String documento = ValidadorDocumentoCliente.normalizarEValidar(
                tipoDocumento, command.documento());

        if (clienteCadastroPort.existePorDocumento(documento)) {
            throw new DocumentoDuplicadoException("Já existe um cadastro com esse documento.");
        }

        Cliente cliente = new Cliente();
        cliente.setNome(nome);
        cliente.setTipoDocumento(tipoDocumento);
        cliente.setDocumento(documento);

        Cliente clienteSalvo = clienteCadastroPort.salvarCliente(cliente);
        return new ClienteCadastrado(
                clienteSalvo.getId(),
                clienteSalvo.getNome(),
                clienteSalvo.getTipoDocumento()
        );
    }
}
