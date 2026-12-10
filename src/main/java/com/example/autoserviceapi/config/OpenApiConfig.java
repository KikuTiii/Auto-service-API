package com.example.autoserviceapi.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(info = @Info(
        title = "Auto Service API",
        version = "1.0.0",
        description = "API de atendimento, ordens de serviço, catálogo e estoque da oficina. " +
                "As rotas administrativas exigem papel ADMIN; clientes podem consultar e decidir " +
                "orçamentos somente das próprias ordens de serviço."
))
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "Use o accessToken retornado por POST /auth/login. Informe somente o token; " +
                "o Swagger UI adiciona o prefixo Bearer."
)
public class OpenApiConfig {
}
