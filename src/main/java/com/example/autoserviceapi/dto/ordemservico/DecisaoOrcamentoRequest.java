package com.example.autoserviceapi.dto.ordemservico;

import com.example.autoserviceapi.domain.enums.TipoDocumento;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DecisaoOrcamentoRequest(
        @NotNull(message = "Informe o tipo de documento.")
        TipoDocumento tipoDocumento,

        @NotBlank(message = "Informe o documento do cliente.")
        @Size(max = 18, message = "O documento deve ter no máximo 18 caracteres.")
        String documento
) {
}
