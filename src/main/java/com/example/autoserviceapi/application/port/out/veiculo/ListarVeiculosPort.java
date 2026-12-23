package com.example.autoserviceapi.application.port.out.veiculo;

import com.example.autoserviceapi.domain.Veiculo;

import java.util.List;

public interface ListarVeiculosPort {

    List<Veiculo> listarPorIdCrescente();
}
