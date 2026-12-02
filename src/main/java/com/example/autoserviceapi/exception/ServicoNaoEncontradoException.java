package com.example.autoserviceapi.exception;

public class ServicoNaoEncontradoException extends RuntimeException {
    public ServicoNaoEncontradoException(Long id) {
        super("Serviço " + id + " não encontrado.");
    }
}
