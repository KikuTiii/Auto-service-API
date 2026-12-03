package com.example.autoserviceapi.dto.ordemservico;

import com.example.autoserviceapi.domain.ItemServicoOs;
import com.example.autoserviceapi.domain.OrdemServico;
import com.example.autoserviceapi.domain.enums.StatusOrdemServico;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrdemServicoResponse(
        Long ordemServicoId,
        Long clienteId,
        Long veiculoId,
        StatusOrdemServico status,
        Instant dataSolicitacao,
        List<ItemServicoResponse> servicos
) {
    public static OrdemServicoResponse fromEntity(OrdemServico ordem, List<ItemServicoOs> itens) {
        return new OrdemServicoResponse(
                ordem.getId(),
                ordem.getCliente().getId(),
                ordem.getVeiculo().getId(),
                ordem.getStatus(),
                ordem.getDataSolicitacao(),
                itens.stream()
                        .map(item -> new ItemServicoResponse(
                                item.getServico().getId(),
                                item.getServico().getNome(),
                                item.getPrecoUnitarioAplicado()))
                        .toList()
        );
    }

    public record ItemServicoResponse(Long servicoId, String nome, BigDecimal precoUnitarioAplicado) {
    }
}
