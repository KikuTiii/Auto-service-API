package com.example.autoserviceapi.application.port.out.auth;

import com.example.autoserviceapi.domain.Usuario;

import java.util.Optional;

public interface BuscarUsuarioPorUsernamePort {

    Optional<Usuario> buscarPorUsernameIgnoreCase(String username);
}
