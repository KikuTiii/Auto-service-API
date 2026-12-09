package com.example.autoserviceapi.exception;

public class ClienteNaoAutorizadoException extends RuntimeException {
    public ClienteNaoAutorizadoException() {
        super("O documento informado não pertence ao cliente desta ordem de serviço.");
    }
}
