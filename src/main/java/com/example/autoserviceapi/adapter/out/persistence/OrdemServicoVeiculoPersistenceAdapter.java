package com.example.autoserviceapi.adapter.out.persistence;

import com.example.autoserviceapi.application.port.out.veiculo.VerificarVeiculoVinculadoAOrdemPort;
import com.example.autoserviceapi.repository.OrdemServicoRepository;
import org.springframework.stereotype.Repository;

@Repository
public class OrdemServicoVeiculoPersistenceAdapter implements VerificarVeiculoVinculadoAOrdemPort {

    private final OrdemServicoRepository ordemServicoRepository;

    public OrdemServicoVeiculoPersistenceAdapter(OrdemServicoRepository ordemServicoRepository) {
        this.ordemServicoRepository = ordemServicoRepository;
    }

    @Override
    public boolean possuiOrdemServico(Long veiculoId) {
        return ordemServicoRepository.existsByVeiculo_Id(veiculoId);
    }
}
