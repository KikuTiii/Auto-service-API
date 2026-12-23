package com.example.autoserviceapi.adapter.out.persistence;

import com.example.autoserviceapi.application.port.out.pecainsumo.BuscarPecaInsumoPort;
import com.example.autoserviceapi.application.port.out.pecainsumo.DeletarPecaInsumoPort;
import com.example.autoserviceapi.application.port.out.pecainsumo.ListarPecasInsumosPort;
import com.example.autoserviceapi.application.port.out.pecainsumo.SalvarPecaInsumoPort;
import com.example.autoserviceapi.domain.PecaInsumo;
import com.example.autoserviceapi.exception.PecaInsumoVinculadoAOrdemException;
import com.example.autoserviceapi.repository.PecaInsumoRepository;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class PecaInsumoPersistenceAdapter implements
        SalvarPecaInsumoPort,
        BuscarPecaInsumoPort,
        ListarPecasInsumosPort,
        DeletarPecaInsumoPort {

    private final PecaInsumoRepository pecaInsumoRepository;
    private final DomainPersistenceMapper mapper;

    public PecaInsumoPersistenceAdapter(
            PecaInsumoRepository pecaInsumoRepository,
            DomainPersistenceMapper mapper
    ) {
        this.pecaInsumoRepository = pecaInsumoRepository;
        this.mapper = mapper;
    }

    @Override
    public PecaInsumo salvar(PecaInsumo pecaInsumo) {
        return mapper.toDomain(pecaInsumoRepository.saveAndFlush(mapper.toEntity(pecaInsumo)));
    }

    @Override
    public Optional<PecaInsumo> buscarPorId(Long pecaInsumoId) {
        return pecaInsumoRepository.findById(pecaInsumoId).map(mapper::toDomain);
    }

    @Override
    public Optional<PecaInsumo> buscarParaAlteracao(Long pecaInsumoId) {
        return pecaInsumoRepository.findOneById(pecaInsumoId).map(mapper::toDomain);
    }

    @Override
    public List<PecaInsumo> listarPorIdCrescente() {
        return pecaInsumoRepository.findAllByOrderByIdAsc().stream().map(mapper::toDomain).toList();
    }

    @Override
    public void deletar(PecaInsumo pecaInsumo) {
        try {
            pecaInsumoRepository.deleteById(pecaInsumo.getId());
            pecaInsumoRepository.flush();
        } catch (DataIntegrityViolationException erro) {
            for (Throwable causa = erro.getCause(); causa != null; causa = causa.getCause()) {
                if (causa instanceof ConstraintViolationException violacao
                        && "item_peca_os_peca_insumo_id_fkey".equals(violacao.getConstraintName())) {
                    throw new PecaInsumoVinculadoAOrdemException(
                            "A peça ou o insumo possui ordens de serviço vinculadas.", erro);
                }
            }
            throw erro;
        }
    }
}
