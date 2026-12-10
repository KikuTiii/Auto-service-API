package com.example.autoserviceapi.controller;

import com.example.autoserviceapi.dto.auth.CriarContaClienteRequest;
import com.example.autoserviceapi.dto.auth.LoginRequest;
import com.example.autoserviceapi.dto.auth.TokenResponse;
import com.example.autoserviceapi.service.AutenticacaoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/auth")
@Tag(name = "Autenticação", description = "Login e provisionamento de acesso")
public class AuthController {
    private final AutenticacaoService autenticacaoService;
    public AuthController(AutenticacaoService autenticacaoService) { this.autenticacaoService = autenticacaoService; }

    @PostMapping("/login")
    @Operation(summary = "Autenticar e emitir um JWT", description = "Retorna um access token Bearer válido por 15 minutos.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Credenciais válidas; JWT emitido"),
            @ApiResponse(responseCode = "401", description = "Usuário ou senha inválidos"),
            @ApiResponse(responseCode = "400", description = "Requisição inválida")
    })
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        return autenticacaoService.login(request);
    }

    @PostMapping("/clientes/{clienteId}/conta")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Criar conta de acesso para um cliente", security = @SecurityRequirement(name = "bearerAuth"))
    public void criarContaCliente(@PathVariable Long clienteId,
            @Valid @RequestBody CriarContaClienteRequest request) {
        autenticacaoService.criarContaCliente(clienteId, request);
    }
}
