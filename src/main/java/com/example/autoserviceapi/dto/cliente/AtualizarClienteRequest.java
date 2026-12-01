package com.example.autoserviceapi.dto.cliente;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AtualizarClienteRequest(
        @NotBlank(message = "Informe o nome.")
        @Size(max = 150, message = "O nome deve ter no máximo 150 caracteres.")
        String nome
) {
}
