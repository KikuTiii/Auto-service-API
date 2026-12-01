package com.example.autoserviceapi.exception;

public class VeiculoNaoEncontradoException extends RuntimeException {
    public VeiculoNaoEncontradoException(Long id) {
        super("Veiculo " + id + " não encontrado.");
    }
}
