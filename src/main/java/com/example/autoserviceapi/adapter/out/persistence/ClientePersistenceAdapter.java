package com.example.autoserviceapi.adapter.out.persistence;

import com.example.autoserviceapi.application.port.out.cliente.ClienteCadastroPort;
import com.example.autoserviceapi.application.port.out.cliente.BuscarClienteAtivoPorIdPort;
import com.example.autoserviceapi.application.port.out.cliente.BuscarClienteAtivoPorDocumentoPort;
import com.example.autoserviceapi.application.port.out.cliente.BuscarClienteParaAtualizacaoPort;
import com.example.autoserviceapi.application.port.out.cliente.BuscarClienteParaDesativacaoPort;
import com.example.autoserviceapi.application.port.out.cliente.ListarClientesAtivosPort;
import com.example.autoserviceapi.adapter.out.persistence.entity.ClienteJpaEntity;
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
    private final DomainPersistenceMapper mapper;

    public ClientePersistenceAdapter(ClienteRepository clienteRepository, DomainPersistenceMapper mapper) {
        this.clienteRepository = clienteRepository;
        this.mapper = mapper;
    }

    @Override
    public List<Cliente> listarClientesAtivosPorIdCrescente() {
        return clienteRepository.findAllByAtivoTrueOrderByIdAsc().stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public boolean existePorDocumento(String documento) {
        return clienteRepository.existsByDocumento(documento);
    }

    @Override
    public Optional<Cliente> buscarAtivoPorId(Long id) {
        return clienteRepository.findByIdAndAtivoTrue(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Cliente> buscarAtivoPorDocumento(TipoDocumento tipoDocumento, String documento) {
        return clienteRepository.findByTipoDocumentoAndDocumentoAndAtivoTrue(tipoDocumento, documento)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<Cliente> buscarParaAtualizacao(Long clienteId) {
        return clienteRepository.findOneById(clienteId).map(mapper::toDomain);
    }

    @Override
    public Optional<Cliente> buscarParaDesativacao(Long clienteId) {
        return clienteRepository.findOneById(clienteId).map(mapper::toDomain);
    }

    @Override
    public Cliente salvarCliente(Cliente cliente) {
        try {
            ClienteJpaEntity salvo = clienteRepository.saveAndFlush(mapper.toEntity(cliente));
            return mapper.toDomain(salvo);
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
