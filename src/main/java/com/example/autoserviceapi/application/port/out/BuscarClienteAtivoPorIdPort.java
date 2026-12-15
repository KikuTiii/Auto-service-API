package com.example.autoserviceapi.application.port.out;

import com.example.autoserviceapi.domain.Cliente;

import java.util.Optional;

public interface BuscarClienteAtivoPorIdPort {

    Optional<Cliente> buscarAtivoPorId(Long id);
}
