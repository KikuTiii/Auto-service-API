package com.example.autoserviceapi.adapter.out.persistence;

import com.example.autoserviceapi.application.port.in.servico.TempoMedioServico;
import com.example.autoserviceapi.application.port.out.servico.ConsultarTemposMediosPort;
import com.example.autoserviceapi.application.port.out.servico.VerificarServicoVinculadoAOrdemPort;
import com.example.autoserviceapi.repository.ItemServicoOsRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ItemServicoOsConsultaPersistenceAdapter implements
        ConsultarTemposMediosPort,
        VerificarServicoVinculadoAOrdemPort {

    private final ItemServicoOsRepository itemServicoOsRepository;

    public ItemServicoOsConsultaPersistenceAdapter(ItemServicoOsRepository itemServicoOsRepository) {
        this.itemServicoOsRepository = itemServicoOsRepository;
    }

    @Override
    public List<TempoMedioServico> consultarTemposMedios() {
        return itemServicoOsRepository.consultarTemposMedios();
    }

    @Override
    public boolean possuiOrdemServico(Long servicoId) {
        return itemServicoOsRepository.existsByServico_Id(servicoId);
    }
}
