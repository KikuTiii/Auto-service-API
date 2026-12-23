package com.example.autoserviceapi.adapter.out.persistence;

import com.example.autoserviceapi.application.port.out.servico.BuscarServicoPort;
import com.example.autoserviceapi.application.port.out.servico.DeletarServicoPort;
import com.example.autoserviceapi.application.port.out.servico.ListarServicosPort;
import com.example.autoserviceapi.application.port.out.servico.SalvarServicoPort;
import com.example.autoserviceapi.domain.Servico;
import com.example.autoserviceapi.exception.ServicoVinculadoAOrdemException;
import com.example.autoserviceapi.repository.ServicoRepository;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class ServicoPersistenceAdapter implements
        SalvarServicoPort,
        BuscarServicoPort,
        ListarServicosPort,
        DeletarServicoPort {

    private final ServicoRepository servicoRepository;
    private final DomainPersistenceMapper mapper;

    public ServicoPersistenceAdapter(ServicoRepository servicoRepository, DomainPersistenceMapper mapper) {
        this.servicoRepository = servicoRepository;
        this.mapper = mapper;
    }

    @Override
    public Servico salvar(Servico servico) {
        return mapper.toDomain(servicoRepository.saveAndFlush(mapper.toEntity(servico)));
    }

    @Override
    public Optional<Servico> buscarPorId(Long servicoId) {
        return servicoRepository.findById(servicoId).map(mapper::toDomain);
    }

    @Override
    public Optional<Servico> buscarParaAlteracao(Long servicoId) {
        return servicoRepository.findOneById(servicoId).map(mapper::toDomain);
    }

    @Override
    public List<Servico> listarPorIdCrescente() {
        return servicoRepository.findAllByOrderByIdAsc().stream().map(mapper::toDomain).toList();
    }

    @Override
    public void deletar(Servico servico) {
        try {
            servicoRepository.deleteById(servico.getId());
            servicoRepository.flush();
        } catch (DataIntegrityViolationException erro) {
            for (Throwable causa = erro.getCause(); causa != null; causa = causa.getCause()) {
                if (causa instanceof ConstraintViolationException violacao
                        && "item_servico_os_servico_id_fkey".equals(violacao.getConstraintName())) {
                    throw new ServicoVinculadoAOrdemException(servico.getId(), erro);
                }
            }
            throw erro;
        }
    }
}
