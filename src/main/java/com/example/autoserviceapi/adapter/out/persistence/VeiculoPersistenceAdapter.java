package com.example.autoserviceapi.adapter.out.persistence;

import com.example.autoserviceapi.application.port.out.veiculo.BuscarVeiculoPorIdPort;
import com.example.autoserviceapi.application.port.out.veiculo.DeletarVeiculoPort;
import com.example.autoserviceapi.application.port.out.veiculo.ListarVeiculosPort;
import com.example.autoserviceapi.application.port.out.veiculo.VeiculoCadastroPort;
import com.example.autoserviceapi.application.port.out.veiculo.AtualizarVeiculoPort;
import com.example.autoserviceapi.adapter.out.persistence.entity.ClienteJpaEntity;
import com.example.autoserviceapi.adapter.out.persistence.entity.VeiculoJpaEntity;
import com.example.autoserviceapi.domain.Veiculo;
import com.example.autoserviceapi.exception.PlacaDuplicadaException;
import com.example.autoserviceapi.exception.VeiculoVinculadoAOrdemException;
import com.example.autoserviceapi.repository.VeiculoRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class VeiculoPersistenceAdapter implements
        VeiculoCadastroPort,
        BuscarVeiculoPorIdPort,
        ListarVeiculosPort,
        AtualizarVeiculoPort,
        DeletarVeiculoPort {

    private final VeiculoRepository veiculoRepository;
    private final DomainPersistenceMapper mapper;

    @PersistenceContext
    private EntityManager entityManager;

    public VeiculoPersistenceAdapter(VeiculoRepository veiculoRepository, DomainPersistenceMapper mapper) {
        this.veiculoRepository = veiculoRepository;
        this.mapper = mapper;
    }

    @Override
    public boolean existePorPlaca(String placa) {
        return veiculoRepository.existsByPlaca(placa);
    }

    @Override
    public Optional<Veiculo> buscarPorId(Long id) {
        return veiculoRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Veiculo> listarPorIdCrescente() {
        return veiculoRepository.findAllByOrderByIdAsc().stream().map(mapper::toDomain).toList();
    }

    @Override
    public Veiculo salvarAlteracoes(Veiculo veiculo) {
        return salvarVeiculo(veiculo);
    }

    @Override
    public void deletar(Veiculo veiculo) {
        try {
            veiculoRepository.deleteById(veiculo.getId());
            veiculoRepository.flush();
        } catch (DataIntegrityViolationException erro) {
            for (Throwable causa = erro.getCause(); causa != null; causa = causa.getCause()) {
                if (causa instanceof ConstraintViolationException violacao
                        && "fk_os_veiculo_cliente".equals(violacao.getConstraintName())) {
                    throw new VeiculoVinculadoAOrdemException(
                            "O veículo possui ordens de serviço vinculadas.");
                }
            }
            throw erro;
        }
    }

    @Override
    public Veiculo salvarVeiculo(Veiculo veiculo) {
        try {
            ClienteJpaEntity cliente = entityManager.getReference(
                    ClienteJpaEntity.class, veiculo.getCliente().getId());
            VeiculoJpaEntity salvo = veiculoRepository.saveAndFlush(mapper.toEntity(veiculo, cliente));
            return mapper.toDomain(salvo);
        } catch (DataIntegrityViolationException erro) {
            for (Throwable causa = erro.getCause(); causa != null; causa = causa.getCause()) {
                if (causa instanceof ConstraintViolationException violacao
                        && "uq_veiculo_placa".equals(violacao.getConstraintName())) {
                    throw new PlacaDuplicadaException("Já existe um veículo com essa placa.");
                }
            }
            throw erro;
        }
    }
}
