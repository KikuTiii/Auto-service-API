package com.example.autoserviceapi.exception;

public class PecaInsumoNaoEncontradoException extends RuntimeException {
    public PecaInsumoNaoEncontradoException(Long id) {
        super("PecaInsumo " + id + " não encontrado.");
    }
}
