package com.example.autoserviceapi.repository;

import com.example.autoserviceapi.adapter.out.persistence.entity.ItemServicoOsJpaEntity;
import com.example.autoserviceapi.application.port.in.servico.TempoMedioServico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ItemServicoOsRepository extends JpaRepository<ItemServicoOsJpaEntity, Long> {

    boolean existsByServico_Id(Long servicoId);

    @Query("""
            select new com.example.autoserviceapi.application.port.in.servico.TempoMedioServico(
                item.servico.id, item.servico.nome, avg(item.duracaoExecucaoMinutos), count(item.id))
            from ItemServicoOsJpaEntity item
            where item.duracaoExecucaoMinutos is not null
            group by item.servico.id, item.servico.nome
            order by item.servico.nome
            """)
    List<TempoMedioServico> consultarTemposMedios();

    @Query("""
            select item
            from ItemServicoOsJpaEntity item
            join fetch item.servico
            where item.ordemServico.id in :ordemIds
            order by item.id
            """)
    List<ItemServicoOsJpaEntity> buscarPorOrdens(List<Long> ordemIds);
}
