package com.example.autoserviceapi.adapter.out.persistence;

import com.example.autoserviceapi.application.port.out.pecainsumo.VerificarPecaInsumoVinculadoAOrdemPort;
import com.example.autoserviceapi.repository.ItemPecaOsRepository;
import org.springframework.stereotype.Repository;

@Repository
public class ItemPecaOsConsultaPersistenceAdapter implements VerificarPecaInsumoVinculadoAOrdemPort {

    private final ItemPecaOsRepository itemPecaOsRepository;

    public ItemPecaOsConsultaPersistenceAdapter(ItemPecaOsRepository itemPecaOsRepository) {
        this.itemPecaOsRepository = itemPecaOsRepository;
    }

    @Override
    public boolean possuiOrdemServico(Long pecaInsumoId) {
        return itemPecaOsRepository.existsByPecaInsumo_Id(pecaInsumoId);
    }
}
