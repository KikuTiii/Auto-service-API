package com.example.autoserviceapi.adapter.out.persistence;

import com.example.autoserviceapi.application.port.out.ordemservico.ItemServicoOrdemServicoPort;
import com.example.autoserviceapi.domain.ItemServicoOs;
import com.example.autoserviceapi.domain.Servico;
import com.example.autoserviceapi.repository.ItemServicoOsRepository;
import com.example.autoserviceapi.repository.ServicoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ItemServicoOrdemServicoPersistenceAdapter implements ItemServicoOrdemServicoPort {

    private final ServicoRepository servicoRepository;
    private final ItemServicoOsRepository itemServicoOsRepository;

    public ItemServicoOrdemServicoPersistenceAdapter(
            ServicoRepository servicoRepository,
            ItemServicoOsRepository itemServicoOsRepository
    ) {
        this.servicoRepository = servicoRepository;
        this.itemServicoOsRepository = itemServicoOsRepository;
    }

    @Override
    public List<Servico> buscarServicosPorIds(List<Long> ids) {
        return servicoRepository.findAllById(ids);
    }

    @Override
    public List<ItemServicoOs> buscarPorOrdens(List<Long> ordemServicoIds) {
        return itemServicoOsRepository.buscarPorOrdens(ordemServicoIds);
    }

    @Override
    public List<ItemServicoOs> salvarTodos(List<ItemServicoOs> itens) {
        return itemServicoOsRepository.saveAll(itens);
    }
}
