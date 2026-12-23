package com.example.autoserviceapi.application.port.out.auth;

import com.example.autoserviceapi.domain.Usuario;

import java.time.Instant;

public interface EmitirTokenPort {

    TokenEmitido emitir(Usuario usuario);

    record TokenEmitido(String valor, Instant expiraEm) {
    }
}
