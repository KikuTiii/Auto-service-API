package com.example.autoserviceapi.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CriarContaClienteRequest(
        @NotBlank @Size(max = 120) String username,
        @NotBlank @Size(min = 12, max = 72) String password) {}
