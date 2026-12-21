package com.example.autoserviceapi.application.port.in.cliente;

public record AtualizarClienteCommand(
        Long clienteId,
        String nome
) {
}
