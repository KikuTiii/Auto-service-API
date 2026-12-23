package com.example.autoserviceapi.application.port.out.ordemservico;

import com.example.autoserviceapi.domain.ItemServicoOs;
import com.example.autoserviceapi.domain.Servico;

import java.util.List;

public interface ItemServicoOrdemServicoPort {

    List<Servico> buscarServicosPorIds(List<Long> ids);

    List<ItemServicoOs> buscarPorOrdens(List<Long> ordemServicoIds);

    List<ItemServicoOs> salvarTodos(List<ItemServicoOs> itens);
}
