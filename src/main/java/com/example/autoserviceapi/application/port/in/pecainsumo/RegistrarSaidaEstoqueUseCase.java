package com.example.autoserviceapi.application.port.in.pecainsumo;

public interface RegistrarSaidaEstoqueUseCase {

    PecaInsumoDetalhe registrarSaida(MovimentarEstoqueCommand command);
}
