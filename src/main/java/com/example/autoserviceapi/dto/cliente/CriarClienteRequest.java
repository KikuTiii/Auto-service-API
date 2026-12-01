package com.example.autoserviceapi.dto.cliente;

import com.example.autoserviceapi.domain.enums.TipoDocumento;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CriarClienteRequest(
        @NotBlank(message = "Informe o nome.")
        @Size(max = 150, message = "O nome deve ter no máximo 150 caracteres.")
        String nome,

        @NotNull(message = "Informe o tipo de documento.")
        TipoDocumento tipoDocumento,

        @NotBlank(message = "Informe o documento.")
        @Size(max = 18, message = "O documento deve ter no máximo 18 caracteres.")
        String documento
) {
}
