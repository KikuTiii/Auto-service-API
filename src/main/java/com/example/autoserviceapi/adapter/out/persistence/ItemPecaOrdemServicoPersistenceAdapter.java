package com.example.autoserviceapi.adapter.out.persistence;

import com.example.autoserviceapi.application.port.out.ordemservico.ItemPecaOrdemServicoPort;
import com.example.autoserviceapi.domain.ItemPecaOs;
import com.example.autoserviceapi.repository.ItemPecaOsRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ItemPecaOrdemServicoPersistenceAdapter implements ItemPecaOrdemServicoPort {

    private final ItemPecaOsRepository itemPecaOsRepository;

    public ItemPecaOrdemServicoPersistenceAdapter(ItemPecaOsRepository itemPecaOsRepository) {
        this.itemPecaOsRepository = itemPecaOsRepository;
    }

    @Override
    public List<ItemPecaOs> buscarPorOrdens(List<Long> ordemServicoIds) {
        return itemPecaOsRepository.buscarPorOrdens(ordemServicoIds);
    }

    @Override
    public boolean existePorOrdemEPeca(Long ordemServicoId, Long pecaInsumoId) {
        return itemPecaOsRepository.existsByOrdemServicoIdAndPecaInsumoId(ordemServicoId, pecaInsumoId);
    }

    @Override
    public ItemPecaOs salvar(ItemPecaOs item) {
        return itemPecaOsRepository.save(item);
    }
}
