package com.example.autoserviceapi.service;

import com.example.autoserviceapi.domain.Cliente;
import com.example.autoserviceapi.domain.Veiculo;
import com.example.autoserviceapi.dto.veiculo.AtualizarVeiculoRequest;
import com.example.autoserviceapi.dto.veiculo.CriarVeiculoRequest;
import com.example.autoserviceapi.dto.veiculo.VeiculoResponse;
import com.example.autoserviceapi.exception.ClienteNaoEncontradoException;
import com.example.autoserviceapi.exception.PlacaDuplicadaException;
import com.example.autoserviceapi.exception.PlacaInvalidaException;
import com.example.autoserviceapi.exception.VeiculoNaoEncontradoException;
import com.example.autoserviceapi.exception.VeiculoVinculadoAOrdemException;
import com.example.autoserviceapi.repository.ClienteRepository;
import com.example.autoserviceapi.repository.VeiculoRepository;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class VeiculoService {

    private final VeiculoRepository veiculoRepository;
    private final ClienteRepository clienteRepository;

    public VeiculoService(VeiculoRepository veiculoRepository, ClienteRepository clienteRepository) {
        this.veiculoRepository = veiculoRepository;
        this.clienteRepository = clienteRepository;
    }

    public VeiculoResponse cadastrar(CriarVeiculoRequest request) {
        String placa = normalizarPlaca(request.placa());

        Cliente cliente = clienteRepository.findByIdAndAtivoTrue(request.clienteId())
                .orElseThrow(() -> new ClienteNaoEncontradoException(request.clienteId()));

        if (veiculoRepository.existsByPlaca(placa)) {
            throw new PlacaDuplicadaException("Já existe um veículo com essa placa.");
        }

        Veiculo veiculo = new Veiculo();
        veiculo.setCliente(cliente);
        veiculo.setPlaca(placa);
        veiculo.setMarca(request.marca().strip());
        veiculo.setModelo(request.modelo().strip());
        veiculo.setAno(request.ano());

        Veiculo veiculoSalvo = salvarVeiculo(veiculo);
        return VeiculoResponse.fromEntity(veiculoSalvo);
    }

    @Transactional(readOnly = true)
    public VeiculoResponse buscarPorId(Long id) {
        return veiculoRepository.findById(id)
                .map(VeiculoResponse::fromEntity)
                .orElseThrow(() -> new VeiculoNaoEncontradoException(id));
    }

    @Transactional(readOnly = true)
    public List<VeiculoResponse> listar(){
        return veiculoRepository.findAll().stream()
                .map(VeiculoResponse::fromEntity)
                .toList();
    }

    @Transactional
    public VeiculoResponse atualizar(Long id, AtualizarVeiculoRequest request) {
        Veiculo veiculo = veiculoRepository.findById(id)
                .orElseThrow(() -> new VeiculoNaoEncontradoException(id));

        String placa = normalizarPlaca(request.placa());

        if (!placa.equals(veiculo.getPlaca()) && veiculoRepository.existsByPlaca(placa)) {
            throw new PlacaDuplicadaException("Já existe um veículo com essa placa.");
        }

        veiculo.setPlaca(placa);
        veiculo.setMarca(request.marca().strip());
        veiculo.setModelo(request.modelo().strip());
        veiculo.setAno(request.ano());

        return VeiculoResponse.fromEntity(salvarVeiculo(veiculo));
    }

    @Transactional
    public void deletar(Long id) {
        Veiculo veiculo = veiculoRepository.findById(id)
                .orElseThrow(() -> new VeiculoNaoEncontradoException(id));

        try {
            veiculoRepository.delete(veiculo);
            veiculoRepository.flush();
        } catch (DataIntegrityViolationException erro) {
            Throwable causa = erro.getCause();

            while (causa != null) {
                if (causa instanceof ConstraintViolationException violacao
                        && "fk_os_veiculo_cliente".equals(violacao.getConstraintName())) {
                    throw new VeiculoVinculadoAOrdemException(
                            "O veículo possui ordens de serviço vinculadas.");
                }
                causa = causa.getCause();
            }

            throw erro;
        }
    }

    private Veiculo salvarVeiculo(Veiculo veiculo) {
        try {
            return veiculoRepository.saveAndFlush(veiculo);
        } catch (DataIntegrityViolationException erro) {
            Throwable causa = erro.getCause();

            while (causa != null) {
                if (causa instanceof ConstraintViolationException violacao
                        && "uq_veiculo_placa".equals(violacao.getConstraintName())) {
                    throw new PlacaDuplicadaException("Já existe um veículo com essa placa.");
                }
                causa = causa.getCause();
            }

            throw erro;
        }
    }

    private String normalizarPlaca(String placa) {
        String valor = placa.strip().toUpperCase(Locale.ROOT);

        boolean formatoAntigo = valor.matches("[A-Z]{3}-?[0-9]{4}");
        boolean formatoMercosul = valor.matches("[A-Z]{3}[0-9][A-Z][0-9]{2}");

        if (!formatoAntigo && !formatoMercosul) {
            throw new PlacaInvalidaException(
                    "Informe uma placa no formato ABC1234, ABC-1234 ou ABC1D23."
            );
        }

        return valor.replace("-", "");
    }
}
