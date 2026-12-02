package com.example.autoserviceapi.dto.pecaInsumo;

import com.example.autoserviceapi.domain.PecaInsumo;
import com.example.autoserviceapi.domain.enums.TipoPecaInsumo;

import java.math.BigDecimal;

public record PecaInsumoResponse(
        Long pecaInsumoId,
        String nome,
        TipoPecaInsumo tipo,
        BigDecimal precoAtual,
        Integer quantidadeEstoque
) {
    public static PecaInsumoResponse fromEntity(PecaInsumo item) {
        return new PecaInsumoResponse(
                item.getId(),
                item.getNome(),
                item.getTipo(),
                item.getPrecoAtual(),
                item.getQuantidadeEstoque()
        );
    }
}
