package com.example.autoserviceapi.adapter.out.persistence;

import com.example.autoserviceapi.application.port.out.veiculo.BuscarVeiculoPorIdPort;
import com.example.autoserviceapi.application.port.out.veiculo.ListarVeiculosPort;
import com.example.autoserviceapi.application.port.out.veiculo.VeiculoCadastroPort;
import com.example.autoserviceapi.application.port.out.veiculo.AtualizarVeiculoPort;
import com.example.autoserviceapi.domain.Veiculo;
import com.example.autoserviceapi.exception.PlacaDuplicadaException;
import com.example.autoserviceapi.repository.VeiculoRepository;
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
        AtualizarVeiculoPort {

    private final VeiculoRepository veiculoRepository;

    public VeiculoPersistenceAdapter(VeiculoRepository veiculoRepository) {
        this.veiculoRepository = veiculoRepository;
    }

    @Override
    public boolean existePorPlaca(String placa) {
        return veiculoRepository.existsByPlaca(placa);
    }

    @Override
    public Optional<Veiculo> buscarPorId(Long id) {
        return veiculoRepository.findById(id);
    }

    @Override
    public List<Veiculo> listarPorIdCrescente() {
        return veiculoRepository.findAllByOrderByIdAsc();
    }

    @Override
    public Veiculo salvarAlteracoes(Veiculo veiculo) {
        return salvarVeiculo(veiculo);
    }

    @Override
    public Veiculo salvarVeiculo(Veiculo veiculo) {
        try {
            return veiculoRepository.saveAndFlush(veiculo);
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
