package com.example.autoserviceapi.exception;

public class ClienteNaoEncontradoException extends RuntimeException {
    public ClienteNaoEncontradoException(Long id) {
        super("Cliente " + id + " não encontrado.");
    }
}
