package com.example.autoserviceapi.repository;

import com.example.autoserviceapi.domain.ItemServicoOs;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ItemServicoOsRepository extends JpaRepository<ItemServicoOs, Long> {

    boolean existsByServico_Id(Long servicoId);

    @Query("""
            select item
            from ItemServicoOs item
            join fetch item.servico
            where item.ordemServico.id in :ordemIds
            order by item.id
            """)
    List<ItemServicoOs> buscarPorOrdens(List<Long> ordemIds);
}
