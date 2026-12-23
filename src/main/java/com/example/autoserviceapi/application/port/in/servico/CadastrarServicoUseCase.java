package com.example.autoserviceapi.application.port.in.servico;

public interface CadastrarServicoUseCase {

    ServicoDetalhe cadastrar(CadastrarServicoCommand command);
}
