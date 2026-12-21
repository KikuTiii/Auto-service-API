package com.example.autoserviceapi.application.port.out.cliente;

import com.example.autoserviceapi.domain.Cliente;

import java.util.Optional;

public interface BuscarClienteParaDesativacaoPort {

    Optional<Cliente> buscarParaDesativacao(Long clienteId);
}
