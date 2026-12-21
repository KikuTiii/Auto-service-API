package com.example.autoserviceapi.adapter.out.persistence;

import com.example.autoserviceapi.application.port.out.cliente.ClienteCadastroPort;
import com.example.autoserviceapi.application.port.out.cliente.BuscarClienteAtivoPorIdPort;
import com.example.autoserviceapi.application.port.out.cliente.BuscarClienteAtivoPorDocumentoPort;
import com.example.autoserviceapi.application.port.out.cliente.BuscarClienteParaAtualizacaoPort;
import com.example.autoserviceapi.application.port.out.cliente.BuscarClienteParaDesativacaoPort;
import com.example.autoserviceapi.application.port.out.cliente.ListarClientesAtivosPort;
import com.example.autoserviceapi.domain.Cliente;
import com.example.autoserviceapi.domain.enums.TipoDocumento;
import com.example.autoserviceapi.exception.DocumentoDuplicadoException;
import com.example.autoserviceapi.repository.ClienteRepository;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class ClientePersistenceAdapter implements
        ClienteCadastroPort,
        BuscarClienteAtivoPorIdPort,
        BuscarClienteAtivoPorDocumentoPort,
        ListarClientesAtivosPort,
        BuscarClienteParaAtualizacaoPort,
        BuscarClienteParaDesativacaoPort {

    private final ClienteRepository clienteRepository;

    public ClientePersistenceAdapter(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    @Override
    public List<Cliente> listarClientesAtivosPorIdCrescente(){return clienteRepository.findAllByAtivoTrueOrderByIdAsc();}

    @Override
    public boolean existePorDocumento(String documento) {
        return clienteRepository.existsByDocumento(documento);
    }

    @Override
    public Optional<Cliente> buscarAtivoPorId(Long id) {
        return clienteRepository.findByIdAndAtivoTrue(id);
    }

    @Override
    public Optional<Cliente> buscarAtivoPorDocumento(TipoDocumento tipoDocumento, String documento) {
        return clienteRepository.findByTipoDocumentoAndDocumentoAndAtivoTrue(tipoDocumento, documento);
    }

    @Override
    public Optional<Cliente> buscarParaAtualizacao(Long clienteId) {
        return clienteRepository.findOneById(clienteId);
    }

    @Override
    public Optional<Cliente> buscarParaDesativacao(Long clienteId) {
        return clienteRepository.findOneById(clienteId);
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
