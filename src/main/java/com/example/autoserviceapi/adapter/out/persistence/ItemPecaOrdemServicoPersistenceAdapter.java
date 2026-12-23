package com.example.autoserviceapi.adapter.out.persistence;

import com.example.autoserviceapi.application.port.out.ordemservico.ItemPecaOrdemServicoPort;
import com.example.autoserviceapi.adapter.out.persistence.entity.OrdemServicoJpaEntity;
import com.example.autoserviceapi.adapter.out.persistence.entity.ItemPecaOsJpaEntity;
import com.example.autoserviceapi.adapter.out.persistence.entity.PecaInsumoJpaEntity;
import com.example.autoserviceapi.domain.ItemPecaOs;
import com.example.autoserviceapi.repository.ItemPecaOsRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ItemPecaOrdemServicoPersistenceAdapter implements ItemPecaOrdemServicoPort {

    private final ItemPecaOsRepository itemPecaOsRepository;
    private final DomainPersistenceMapper mapper;

    @PersistenceContext
    private EntityManager entityManager;

    public ItemPecaOrdemServicoPersistenceAdapter(
            ItemPecaOsRepository itemPecaOsRepository,
            DomainPersistenceMapper mapper
    ) {
        this.itemPecaOsRepository = itemPecaOsRepository;
        this.mapper = mapper;
    }

    @Override
    public List<ItemPecaOs> buscarPorOrdens(List<Long> ordemServicoIds) {
        return itemPecaOsRepository.buscarPorOrdens(ordemServicoIds).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public boolean existePorOrdemEPeca(Long ordemServicoId, Long pecaInsumoId) {
        return itemPecaOsRepository.existsByOrdemServicoIdAndPecaInsumoId(ordemServicoId, pecaInsumoId);
    }

    @Override
    public ItemPecaOs salvar(ItemPecaOs item) {
        ItemPecaOsJpaEntity salvo = itemPecaOsRepository.save(mapper.toEntity(
                item,
                entityManager.getReference(OrdemServicoJpaEntity.class, item.getOrdemServico().getId()),
                entityManager.getReference(PecaInsumoJpaEntity.class, item.getPecaInsumo().getId())));
        return mapper.toDomain(salvo);
    }
}
