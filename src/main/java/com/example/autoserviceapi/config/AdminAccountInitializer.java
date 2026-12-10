package com.example.autoserviceapi.config;

import com.example.autoserviceapi.domain.Usuario;
import com.example.autoserviceapi.domain.enums.PapelUsuario;
import com.example.autoserviceapi.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminAccountInitializer {
    @Bean
    ApplicationRunner provisionarAdmin(UsuarioRepository usuarios, PasswordEncoder encoder,
            @Value("${ADMIN_USERNAME:}") String username,
            @Value("${ADMIN_PASSWORD:}") String password) {
        return args -> {
            if (username.isBlank() && password.isBlank()) return;
            if (username.isBlank() || password.length() < 12)
                throw new IllegalStateException("Configure ADMIN_USERNAME e ADMIN_PASSWORD (mínimo 12 caracteres).");
            if (!usuarios.existsByUsernameIgnoreCase(username))
                usuarios.save(new Usuario(username.strip(), encoder.encode(password), PapelUsuario.ADMIN, null));
        };
    }
}
