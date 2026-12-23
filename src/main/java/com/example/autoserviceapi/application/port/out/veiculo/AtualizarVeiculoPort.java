package com.example.autoserviceapi.application.port.out.veiculo;

import com.example.autoserviceapi.domain.Veiculo;

public interface AtualizarVeiculoPort {

    Veiculo salvarAlteracoes(Veiculo veiculo);
}
