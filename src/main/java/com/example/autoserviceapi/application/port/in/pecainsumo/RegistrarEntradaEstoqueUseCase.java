package com.example.autoserviceapi.application.port.in.pecainsumo;

public interface RegistrarEntradaEstoqueUseCase {

    PecaInsumoDetalhe registrarEntrada(MovimentarEstoqueCommand command);
}
