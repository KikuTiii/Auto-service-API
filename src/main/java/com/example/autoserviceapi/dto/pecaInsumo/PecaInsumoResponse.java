package com.example.autoserviceapi.dto.pecaInsumo;

import com.example.autoserviceapi.domain.enums.TipoPecaInsumo;

import java.math.BigDecimal;

public record PecaInsumoResponse(
        Long pecaInsumoId,
        String nome,
        TipoPecaInsumo tipo,
        BigDecimal precoAtual,
        Integer quantidadeEstoque
) {
}
