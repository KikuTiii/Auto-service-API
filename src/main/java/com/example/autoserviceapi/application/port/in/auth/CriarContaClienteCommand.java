package com.example.autoserviceapi.application.port.in.auth;

public record CriarContaClienteCommand(Long clienteId, String username, String password) {
}
