package com.example.autoserviceapi.dto.pecaInsumo;

import com.example.autoserviceapi.domain.enums.TipoPecaInsumo;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record AtualizarPecaInsumoRequest(
        @NotBlank
        @Size(max = 150)
        String nome,

        @NotNull
        TipoPecaInsumo tipo,

        @PositiveOrZero
        @Digits(integer = 10, fraction = 2)
        @NotNull
        BigDecimal precoAtual
) {
}
