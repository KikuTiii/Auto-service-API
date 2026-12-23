package com.example.autoserviceapi.exception;

public class UsernameJaEmUsoException extends RuntimeException {

    public UsernameJaEmUsoException() {
        super("Nome de usuário já está em uso.");
    }
}
