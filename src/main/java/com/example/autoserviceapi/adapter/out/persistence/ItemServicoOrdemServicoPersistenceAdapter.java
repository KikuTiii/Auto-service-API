package com.example.autoserviceapi.adapter.out.persistence;

import com.example.autoserviceapi.application.port.out.ordemservico.ItemServicoOrdemServicoPort;
import com.example.autoserviceapi.adapter.out.persistence.entity.OrdemServicoJpaEntity;
import com.example.autoserviceapi.adapter.out.persistence.entity.ItemServicoOsJpaEntity;
import com.example.autoserviceapi.adapter.out.persistence.entity.ServicoJpaEntity;
import com.example.autoserviceapi.domain.ItemServicoOs;
import com.example.autoserviceapi.domain.Servico;
import com.example.autoserviceapi.repository.ItemServicoOsRepository;
import com.example.autoserviceapi.repository.ServicoRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ItemServicoOrdemServicoPersistenceAdapter implements ItemServicoOrdemServicoPort {

    private final ServicoRepository servicoRepository;
    private final ItemServicoOsRepository itemServicoOsRepository;
    private final DomainPersistenceMapper mapper;

    @PersistenceContext
    private EntityManager entityManager;

    public ItemServicoOrdemServicoPersistenceAdapter(
            ServicoRepository servicoRepository,
            ItemServicoOsRepository itemServicoOsRepository,
            DomainPersistenceMapper mapper
    ) {
        this.servicoRepository = servicoRepository;
        this.itemServicoOsRepository = itemServicoOsRepository;
        this.mapper = mapper;
    }

    @Override
    public List<Servico> buscarServicosPorIds(List<Long> ids) {
        return servicoRepository.findAllById(ids).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<ItemServicoOs> buscarPorOrdens(List<Long> ordemServicoIds) {
        return itemServicoOsRepository.buscarPorOrdens(ordemServicoIds).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<ItemServicoOs> salvarTodos(List<ItemServicoOs> itens) {
        List<ItemServicoOsJpaEntity> entidades = itens.stream()
                .map(item -> mapper.toEntity(
                        item,
                        entityManager.getReference(OrdemServicoJpaEntity.class, item.getOrdemServico().getId()),
                        entityManager.getReference(ServicoJpaEntity.class, item.getServico().getId())))
                .toList();
        return itemServicoOsRepository.saveAll(entidades).stream().map(mapper::toDomain).toList();
    }
}
