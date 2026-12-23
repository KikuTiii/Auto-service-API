package com.example.autoserviceapi.application.port.in.pecainsumo;

public record MovimentarEstoqueCommand(
        Long pecaInsumoId,
        int quantidade
) {
}
