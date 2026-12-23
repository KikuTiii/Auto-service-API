package com.example.autoserviceapi.exception;

public class ClienteAtivoNaoEncontradoException extends RuntimeException {

    public ClienteAtivoNaoEncontradoException() {
        super("Cliente ativo não encontrado.");
    }
}
