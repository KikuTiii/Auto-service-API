package com.example.autoserviceapi.application.port.in.pecainsumo;

import com.example.autoserviceapi.domain.enums.TipoPecaInsumo;

import java.math.BigDecimal;

public record PecaInsumoDetalhe(
        Long pecaInsumoId,
        String nome,
        TipoPecaInsumo tipo,
        BigDecimal precoAtual,
        Integer quantidadeEstoque
) {
}
