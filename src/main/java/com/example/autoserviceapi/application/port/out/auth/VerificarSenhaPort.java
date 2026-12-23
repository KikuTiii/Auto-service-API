package com.example.autoserviceapi.application.port.out.auth;

public interface VerificarSenhaPort {

    boolean corresponde(String senha, String hash);

    String codificar(String senha);
}
