package com.example.autoserviceapi.controller;

import com.example.autoserviceapi.dto.auth.CriarContaClienteRequest;
import com.example.autoserviceapi.dto.auth.LoginRequest;
import com.example.autoserviceapi.dto.auth.TokenResponse;
import com.example.autoserviceapi.service.AutenticacaoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AutenticacaoService autenticacaoService;
    public AuthController(AutenticacaoService autenticacaoService) { this.autenticacaoService = autenticacaoService; }

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        return autenticacaoService.login(request);
    }

    @PostMapping("/clientes/{clienteId}/conta")
    @ResponseStatus(HttpStatus.CREATED)
    public void criarContaCliente(@PathVariable Long clienteId,
            @Valid @RequestBody CriarContaClienteRequest request) {
        autenticacaoService.criarContaCliente(clienteId, request);
    }
}
