package com.example.autoserviceapi.repository;

import com.example.autoserviceapi.adapter.out.persistence.entity.UsuarioJpaEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<UsuarioJpaEntity, Long> {
    Optional<UsuarioJpaEntity> findByUsernameIgnoreCase(String username);
    boolean existsByUsernameIgnoreCase(String username);
    Optional<UsuarioJpaEntity> findByIdAndClienteId(Long id, Long clienteId);
    boolean existsByCliente_Id(Long clienteId);
}
