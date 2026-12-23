package com.example.autoserviceapi.adapter.out.persistence;

import com.example.autoserviceapi.application.port.out.auth.BuscarUsuarioPorUsernamePort;
import com.example.autoserviceapi.application.port.out.auth.SalvarUsuarioPort;
import com.example.autoserviceapi.application.port.out.auth.VerificarDisponibilidadeContaPort;
import com.example.autoserviceapi.adapter.out.persistence.entity.ClienteJpaEntity;
import com.example.autoserviceapi.adapter.out.persistence.entity.UsuarioJpaEntity;
import com.example.autoserviceapi.domain.Usuario;
import com.example.autoserviceapi.repository.UsuarioRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class UsuarioPersistenceAdapter implements
        BuscarUsuarioPorUsernamePort,
        VerificarDisponibilidadeContaPort,
        SalvarUsuarioPort {

    private final UsuarioRepository usuarioRepository;
    private final DomainPersistenceMapper mapper;

    @PersistenceContext
    private EntityManager entityManager;

    public UsuarioPersistenceAdapter(UsuarioRepository usuarioRepository, DomainPersistenceMapper mapper) {
        this.usuarioRepository = usuarioRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<Usuario> buscarPorUsernameIgnoreCase(String username) {
        return usuarioRepository.findByUsernameIgnoreCase(username).map(mapper::toDomain);
    }

    @Override
    public boolean usernameEmUso(String username) {
        return usuarioRepository.existsByUsernameIgnoreCase(username);
    }

    @Override
    public boolean clienteJaPossuiConta(Long clienteId) {
        return usuarioRepository.existsByCliente_Id(clienteId);
    }

    @Override
    public Usuario salvar(Usuario usuario) {
        ClienteJpaEntity cliente = usuario.getCliente() == null
                ? null
                : entityManager.getReference(ClienteJpaEntity.class, usuario.getCliente().getId());
        UsuarioJpaEntity salvo = usuarioRepository.save(mapper.toEntity(usuario, cliente));
        return mapper.toDomain(salvo);
    }
}
