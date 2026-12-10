package com.example.autoserviceapi.repository;

import com.example.autoserviceapi.domain.Usuario;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByUsernameIgnoreCase(String username);
    boolean existsByUsernameIgnoreCase(String username);
    Optional<Usuario> findByIdAndClienteId(Long id, Long clienteId);
    boolean existsByCliente_Id(Long clienteId);
}
