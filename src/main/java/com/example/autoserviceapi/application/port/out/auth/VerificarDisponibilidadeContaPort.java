package com.example.autoserviceapi.application.port.out.auth;

public interface VerificarDisponibilidadeContaPort {

    boolean usernameEmUso(String username);

    boolean clienteJaPossuiConta(Long clienteId);
}
