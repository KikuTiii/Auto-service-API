package com.example.autoserviceapi.application.port.out.cliente;

import com.example.autoserviceapi.domain.Cliente;

import java.util.Optional;

public interface BuscarClienteAtivoPorIdPort {

    Optional<Cliente> buscarAtivoPorId(Long id);
}
