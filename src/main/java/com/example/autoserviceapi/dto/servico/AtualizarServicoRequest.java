package com.example.autoserviceapi.dto.servico;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record AtualizarServicoRequest(
        @NotBlank(message = "Informe o nome.")
        @Size(max = 150, message = "O nome deve ter no máximo 150 caracteres.")
        String nome,

        @NotNull
        @PositiveOrZero
        @Digits(integer = 10, fraction = 2)
        BigDecimal precoAtual
) {
}
