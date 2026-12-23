package com.example.autoserviceapi.adapter.out.persistence;

import com.example.autoserviceapi.application.port.out.ordemservico.OrdemServicoPersistencePort;
import com.example.autoserviceapi.adapter.out.persistence.entity.ClienteJpaEntity;
import com.example.autoserviceapi.adapter.out.persistence.entity.OrdemServicoJpaEntity;
import com.example.autoserviceapi.adapter.out.persistence.entity.VeiculoJpaEntity;
import com.example.autoserviceapi.domain.OrdemServico;
import com.example.autoserviceapi.repository.OrdemServicoRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class OrdemServicoPersistenceAdapter implements OrdemServicoPersistencePort {

    private final OrdemServicoRepository ordemServicoRepository;
    private final DomainPersistenceMapper mapper;

    @PersistenceContext
    private EntityManager entityManager;

    public OrdemServicoPersistenceAdapter(
            OrdemServicoRepository ordemServicoRepository,
            DomainPersistenceMapper mapper
    ) {
        this.ordemServicoRepository = ordemServicoRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<OrdemServico> buscarPorId(Long id) {
        return ordemServicoRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<OrdemServico> buscarParaAlteracao(Long id) {
        return ordemServicoRepository.findOneById(id).map(mapper::toDomain);
    }

    @Override
    public List<OrdemServico> listarPorIdCrescente() {
        return ordemServicoRepository.findAllByOrderByIdAsc().stream()
                .map(mapper::toDomainResumo)
                .toList();
    }

    @Override
    public OrdemServico salvar(OrdemServico ordemServico) {
        ClienteJpaEntity cliente = entityManager.getReference(
                ClienteJpaEntity.class, ordemServico.getCliente().getId());
        VeiculoJpaEntity veiculo = entityManager.getReference(
                VeiculoJpaEntity.class, ordemServico.getVeiculo().getId());
        OrdemServicoJpaEntity salvo = ordemServicoRepository.save(
                mapper.toEntity(ordemServico, cliente, veiculo));
        return mapper.toDomain(salvo);
    }
}
