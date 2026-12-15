package com.example.autoserviceapi.adapter.out.persistence;

import com.example.autoserviceapi.application.port.out.ClienteCadastroPort;
import com.example.autoserviceapi.domain.Cliente;
import com.example.autoserviceapi.exception.DocumentoDuplicadoException;
import com.example.autoserviceapi.repository.ClienteRepository;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

@Repository
public class ClienteCadastroPersistenceAdapter implements ClienteCadastroPort {

    private final ClienteRepository clienteRepository;

    public ClienteCadastroPersistenceAdapter(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    public

    @Override
    public boolean existePorDocumento(String documento) {
        return clienteRepository.existsByDocumento(documento);
    }

    @Override
    public Cliente salvarCliente(Cliente cliente) {
        try {
            return clienteRepository.saveAndFlush(cliente);
        } catch (DataIntegrityViolationException erro) {
            for (Throwable causa = erro.getCause(); causa != null; causa = causa.getCause()) {
                if (causa instanceof ConstraintViolationException violacao
                        && "uq_cliente_documento".equals(violacao.getConstraintName())) {
                    throw new DocumentoDuplicadoException("Já existe um cadastro com esse documento.");
                }
            }
            throw erro;
        }
    }
}
