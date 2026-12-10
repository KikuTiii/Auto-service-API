package com.example.autoserviceapi.service;

import com.example.autoserviceapi.domain.Servico;
import com.example.autoserviceapi.dto.servico.AtualizarServicoRequest;
import com.example.autoserviceapi.dto.servico.CriarServicoRequest;
import com.example.autoserviceapi.dto.servico.ServicoResponse;
import com.example.autoserviceapi.dto.servico.TempoMedioServicoResponse;
import com.example.autoserviceapi.exception.ServicoNaoEncontradoException;
import com.example.autoserviceapi.exception.ServicoVinculadoAOrdemException;
import com.example.autoserviceapi.repository.ServicoRepository;
import com.example.autoserviceapi.repository.ItemServicoOsRepository;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ServicoService {

    private final ServicoRepository servicoRepository;
    private final ItemServicoOsRepository itemServicoOsRepository;

    public ServicoService(ServicoRepository servicoRepository, ItemServicoOsRepository itemServicoOsRepository) {
        this.servicoRepository = servicoRepository;
        this.itemServicoOsRepository = itemServicoOsRepository;
    }

    @Transactional(readOnly = true)
    public List<TempoMedioServicoResponse> consultarTemposMedios() {
        return itemServicoOsRepository.consultarTemposMedios();
    }

    public ServicoResponse cadastrar(CriarServicoRequest request) {
        String nome = request.nome().strip();
        BigDecimal precoAtual = request.precoAtual();

        Servico servico = new Servico();
        servico.setNome(nome);
        servico.setPrecoAtual(precoAtual);

        Servico servicoSalvo = servicoRepository.save(servico);

        return ServicoResponse.fromEntity(servicoSalvo);
    }

    @Transactional(readOnly = true)
    public List<ServicoResponse> listar() {
        return servicoRepository.findAll().stream()
                .map(ServicoResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public ServicoResponse buscarPorId(Long id) {
        return servicoRepository.findById(id)
                .map(ServicoResponse::fromEntity)
                .orElseThrow(() -> new ServicoNaoEncontradoException(id));
    }

    @Transactional
    public ServicoResponse atualizar(Long id, AtualizarServicoRequest request) {
        Servico servico = buscarParaAlteracao(id);
        servico.setNome(request.nome().strip());
        servico.setPrecoAtual(request.precoAtual());
        return ServicoResponse.fromEntity(servico);
    }

    @Transactional
    public void deletar(Long id) {
        Servico servico = buscarParaAlteracao(id);

        if (itemServicoOsRepository.existsByServico_Id(id)) {
            throw new ServicoVinculadoAOrdemException(id, null);
        }

        try {
            servicoRepository.delete(servico);
            servicoRepository.flush();
        } catch (DataIntegrityViolationException erro) {
            for (Throwable causa = erro.getCause(); causa != null; causa = causa.getCause()) {
                if (causa instanceof ConstraintViolationException violacao
                        && "item_servico_os_servico_id_fkey".equals(violacao.getConstraintName())) {
                    throw new ServicoVinculadoAOrdemException(id, erro);
                }
            }
            throw erro;
        }
    }

    private Servico buscarParaAlteracao(Long id) {
        return servicoRepository.findOneById(id)
                .orElseThrow(() -> new ServicoNaoEncontradoException(id));
    }
}
