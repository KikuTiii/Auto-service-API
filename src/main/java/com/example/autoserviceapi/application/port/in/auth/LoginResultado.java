package com.example.autoserviceapi.application.port.in.auth;

import java.time.Instant;

public record LoginResultado(String accessToken, String tokenType, Instant expiresAt) {
}
