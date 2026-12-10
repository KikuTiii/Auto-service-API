package com.example.autoserviceapi.repository;

import com.example.autoserviceapi.domain.ItemServicoOs;
import com.example.autoserviceapi.dto.servico.TempoMedioServicoResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ItemServicoOsRepository extends JpaRepository<ItemServicoOs, Long> {

    boolean existsByServico_Id(Long servicoId);

    @Query("""
            select new com.example.autoserviceapi.dto.servico.TempoMedioServicoResponse(
                item.servico.id, item.servico.nome, avg(item.duracaoExecucaoMinutos), count(item.id))
            from ItemServicoOs item
            where item.duracaoExecucaoMinutos is not null
            group by item.servico.id, item.servico.nome
            order by item.servico.nome
            """)
    List<TempoMedioServicoResponse> consultarTemposMedios();

    @Query("""
            select item
            from ItemServicoOs item
            join fetch item.servico
            where item.ordemServico.id in :ordemIds
            order by item.id
            """)
    List<ItemServicoOs> buscarPorOrdens(List<Long> ordemIds);
}
