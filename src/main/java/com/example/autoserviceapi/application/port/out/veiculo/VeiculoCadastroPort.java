package com.example.autoserviceapi.application.port.out.veiculo;

import com.example.autoserviceapi.domain.Veiculo;

public interface VeiculoCadastroPort {

    boolean existePorPlaca(String placa);

    Veiculo salvarVeiculo(Veiculo veiculo);
}
