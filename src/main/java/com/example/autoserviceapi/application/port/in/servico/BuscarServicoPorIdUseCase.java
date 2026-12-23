package com.example.autoserviceapi.application.port.in.servico;

public interface BuscarServicoPorIdUseCase {

    ServicoDetalhe buscarPorId(Long servicoId);
}
