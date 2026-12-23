package com.example.autoserviceapi.exception;

public class ContaClienteJaExisteException extends RuntimeException {

    public ContaClienteJaExisteException() {
        super("Este cliente já possui conta de acesso.");
    }
}
