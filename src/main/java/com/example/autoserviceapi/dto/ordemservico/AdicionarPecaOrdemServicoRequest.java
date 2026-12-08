package com.example.autoserviceapi.dto.ordemservico;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AdicionarPecaOrdemServicoRequest(
        @NotNull(message = "Informe o ID da peça ou insumo.")
        @Positive(message = "O ID da peça ou insumo deve ser positivo.")
        Long pecaInsumoId,

        @NotNull(message = "Informe a quantidade.")
        @Positive(message = "A quantidade deve ser maior que zero.")
        Integer quantidade
) {
}
