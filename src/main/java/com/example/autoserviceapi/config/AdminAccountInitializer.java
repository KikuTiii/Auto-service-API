package com.example.autoserviceapi.config;

import com.example.autoserviceapi.application.port.out.auth.SalvarUsuarioPort;
import com.example.autoserviceapi.application.port.out.auth.VerificarDisponibilidadeContaPort;
import com.example.autoserviceapi.application.port.out.auth.VerificarSenhaPort;
import com.example.autoserviceapi.domain.Usuario;
import com.example.autoserviceapi.domain.enums.PapelUsuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AdminAccountInitializer {
    @Bean
    ApplicationRunner provisionarAdmin(
            VerificarDisponibilidadeContaPort verificarDisponibilidadeContaPort,
            SalvarUsuarioPort salvarUsuarioPort,
            VerificarSenhaPort verificarSenhaPort,
            @Value("${ADMIN_USERNAME:}") String username,
            @Value("${ADMIN_PASSWORD:}") String password) {
        return args -> {
            if (username.isBlank() && password.isBlank()) return;
            if (username.isBlank() || password.length() < 12)
                throw new IllegalStateException("Configure ADMIN_USERNAME e ADMIN_PASSWORD (mínimo 12 caracteres).");
            String usernameNormalizado = username.strip();
            if (!verificarDisponibilidadeContaPort.usernameEmUso(usernameNormalizado)) {
                salvarUsuarioPort.salvar(new Usuario(
                        usernameNormalizado,
                        verificarSenhaPort.codificar(password),
                        PapelUsuario.ADMIN,
                        null));
            }
        };
    }
}
