package com.example.autoserviceapi.dto.veiculo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CriarVeiculoRequest(
        @Positive
        @NotNull
        Long clienteId,

        @NotBlank
        String placa,

        @NotBlank(message = "Informe a marca.")
        @Size(max = 80, message = "A marca deve ter no máximo 80 caracteres.")
        String marca,

        @NotBlank(message = "Informe o modelo.")
        @Size(max = 80, message = "O modelo deve ter no máximo 80 caracteres.")
        String modelo,

        @NotNull(message = "Informe o ano.")
        @Positive
        Integer ano
){
}
