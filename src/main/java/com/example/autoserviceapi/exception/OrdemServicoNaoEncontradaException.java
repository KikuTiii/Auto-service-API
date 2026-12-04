package com.example.autoserviceapi.exception;

public class OrdemServicoNaoEncontradaException extends RuntimeException {
    public OrdemServicoNaoEncontradaException(Long id) {
        super("Ordem de serviço " + id + " não encontrada.");
    }
}
