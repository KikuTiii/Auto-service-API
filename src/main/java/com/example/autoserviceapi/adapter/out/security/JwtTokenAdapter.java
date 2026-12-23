package com.example.autoserviceapi.adapter.out.security;

import com.example.autoserviceapi.application.port.out.auth.EmitirTokenPort;
import com.example.autoserviceapi.domain.Usuario;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
public class JwtTokenAdapter implements EmitirTokenPort {

    private final JwtEncoder encoder;

    public JwtTokenAdapter(JwtEncoder encoder) {
        this.encoder = encoder;
    }

    @Override
    public TokenEmitido emitir(Usuario usuario) {
        Instant agora = Instant.now();
        Instant expiracao = agora.plus(15, ChronoUnit.MINUTES);
        JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
                .issuer("auto-service-api")
                .issuedAt(agora)
                .expiresAt(expiracao)
                .subject(usuario.getId().toString())
                .audience(List.of("auto-service-api"))
                .claim("username", usuario.getUsername())
                .claim("roles", List.of(usuario.getPapel().name()));
        if (usuario.getCliente() != null) {
            claims.claim("clienteId", usuario.getCliente().getId());
        }
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = encoder.encode(JwtEncoderParameters.from(header, claims.build())).getTokenValue();
        return new TokenEmitido(token, expiracao);
    }
}
