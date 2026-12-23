package com.example.autoserviceapi.adapter.out.persistence;

import com.example.autoserviceapi.application.port.out.ordemservico.OrdemServicoPersistencePort;
import com.example.autoserviceapi.domain.OrdemServico;
import com.example.autoserviceapi.repository.OrdemServicoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class OrdemServicoPersistenceAdapter implements OrdemServicoPersistencePort {

    private final OrdemServicoRepository ordemServicoRepository;

    public OrdemServicoPersistenceAdapter(OrdemServicoRepository ordemServicoRepository) {
        this.ordemServicoRepository = ordemServicoRepository;
    }

    @Override
    public Optional<OrdemServico> buscarPorId(Long id) {
        return ordemServicoRepository.findById(id);
    }

    @Override
    public Optional<OrdemServico> buscarParaAlteracao(Long id) {
        return ordemServicoRepository.findOneById(id);
    }

    @Override
    public List<OrdemServico> listarPorIdCrescente() {
        return ordemServicoRepository.findAllByOrderByIdAsc();
    }

    @Override
    public OrdemServico salvar(OrdemServico ordemServico) {
        return ordemServicoRepository.save(ordemServico);
    }
}
