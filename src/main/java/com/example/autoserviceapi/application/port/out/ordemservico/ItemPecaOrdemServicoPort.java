package com.example.autoserviceapi.application.port.out.ordemservico;

import com.example.autoserviceapi.domain.ItemPecaOs;

import java.util.List;

public interface ItemPecaOrdemServicoPort {

    List<ItemPecaOs> buscarPorOrdens(List<Long> ordemServicoIds);

    boolean existePorOrdemEPeca(Long ordemServicoId, Long pecaInsumoId);

    ItemPecaOs salvar(ItemPecaOs item);
}
