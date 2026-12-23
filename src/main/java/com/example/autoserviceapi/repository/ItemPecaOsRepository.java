package com.example.autoserviceapi.repository;

import com.example.autoserviceapi.adapter.out.persistence.entity.ItemPecaOsJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ItemPecaOsRepository extends JpaRepository<ItemPecaOsJpaEntity, Long> {

    @Query("""
            select item
            from ItemPecaOsJpaEntity item
            join fetch item.pecaInsumo
            where item.ordemServico.id in :ordemIds
            order by item.id
            """)
    List<ItemPecaOsJpaEntity> buscarPorOrdens(List<Long> ordemIds);

    boolean existsByOrdemServicoIdAndPecaInsumoId(Long ordemServicoId, Long pecaInsumoId);

    boolean existsByPecaInsumo_Id(Long pecaInsumoId);
}
