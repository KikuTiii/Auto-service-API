package com.example.autoserviceapi.controller;

import com.example.autoserviceapi.application.port.in.auth.CriarContaClienteCommand;
import com.example.autoserviceapi.application.port.in.auth.CriarContaClienteUseCase;
import com.example.autoserviceapi.application.port.in.auth.LoginCommand;
import com.example.autoserviceapi.application.port.in.auth.LoginUseCase;
import com.example.autoserviceapi.dto.auth.CriarContaClienteRequest;
import com.example.autoserviceapi.dto.auth.LoginRequest;
import com.example.autoserviceapi.dto.auth.TokenResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@Transactional
@RequestMapping("/auth")
@Tag(name = "Autenticação", description = "Login e provisionamento de acesso")
public class AuthController {
    private final LoginUseCase loginUseCase;
    private final CriarContaClienteUseCase criarContaClienteUseCase;

    public AuthController(LoginUseCase loginUseCase, CriarContaClienteUseCase criarContaClienteUseCase) {
        this.loginUseCase = loginUseCase;
        this.criarContaClienteUseCase = criarContaClienteUseCase;
    }

    @Transactional(readOnly = true)
    @PostMapping("/login")
    @Operation(summary = "Autenticar e emitir um JWT", description = "Retorna um access token Bearer válido por 15 minutos.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Credenciais válidas; JWT emitido"),
            @ApiResponse(responseCode = "401", description = "Usuário ou senha inválidos"),
            @ApiResponse(responseCode = "400", description = "Requisição inválida")
    })
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        var resultado = loginUseCase.autenticar(new LoginCommand(request.username(), request.password()));
        return new TokenResponse(resultado.accessToken(), resultado.tokenType(), resultado.expiresAt());
    }

    @PostMapping("/clientes/{clienteId}/conta")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Criar conta de acesso para um cliente", security = @SecurityRequirement(name = "bearerAuth"))
    public void criarContaCliente(@PathVariable Long clienteId,
            @Valid @RequestBody CriarContaClienteRequest request) {
        criarContaClienteUseCase.criarConta(
                new CriarContaClienteCommand(clienteId, request.username(), request.password()));
    }
}
