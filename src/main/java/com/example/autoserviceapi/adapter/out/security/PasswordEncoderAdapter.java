package com.example.autoserviceapi.adapter.out.security;

import com.example.autoserviceapi.application.port.out.auth.VerificarSenhaPort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class PasswordEncoderAdapter implements VerificarSenhaPort {

    private final PasswordEncoder passwordEncoder;

    public PasswordEncoderAdapter(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public boolean corresponde(String senha, String hash) {
        return passwordEncoder.matches(senha, hash);
    }

    @Override
    public String codificar(String senha) {
        return passwordEncoder.encode(senha);
    }
}
