package com.example.autoserviceapi.application.port.out.veiculo;

import com.example.autoserviceapi.domain.Veiculo;

import java.util.Optional;

public interface BuscarVeiculoPorIdPort {

    Optional<Veiculo> buscarPorId(Long id);
}
