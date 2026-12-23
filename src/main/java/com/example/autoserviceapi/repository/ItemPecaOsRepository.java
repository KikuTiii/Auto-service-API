package com.example.autoserviceapi.repository;

import com.example.autoserviceapi.domain.ItemPecaOs;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ItemPecaOsRepository extends JpaRepository<ItemPecaOs, Long> {

    @Query("""
            select item
            from ItemPecaOs item
            join fetch item.pecaInsumo
            where item.ordemServico.id in :ordemIds
            order by item.id
            """)
    List<ItemPecaOs> buscarPorOrdens(List<Long> ordemIds);

    boolean existsByOrdemServicoIdAndPecaInsumoId(Long ordemServicoId, Long pecaInsumoId);

    boolean existsByPecaInsumo_Id(Long pecaInsumoId);
}
