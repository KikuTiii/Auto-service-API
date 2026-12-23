package com.example.autoserviceapi.application.port.in.veiculo;

public interface AtualizarVeiculoUseCase {

    VeiculoAtualizado atualizar(AtualizarVeiculoCommand command);
}
