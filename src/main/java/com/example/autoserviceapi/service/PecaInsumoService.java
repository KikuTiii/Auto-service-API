package com.example.autoserviceapi.service;

import com.example.autoserviceapi.domain.PecaInsumo;

import com.example.autoserviceapi.dto.pecaInsumo.AtualizarPecaInsumoRequest;
import com.example.autoserviceapi.dto.pecaInsumo.CriarPecaInsumoRequest;
import com.example.autoserviceapi.dto.pecaInsumo.PecaInsumoResponse;
import com.example.autoserviceapi.exception.MovimentacaoEstoqueException;
import com.example.autoserviceapi.exception.PecaInsumoComEstoqueException;
import com.example.autoserviceapi.exception.PecaInsumoNaoEncontradoException;
import com.example.autoserviceapi.exception.PecaInsumoVinculadoAOrdemException;
import com.example.autoserviceapi.repository.PecaInsumoRepository;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PecaInsumoService {

    private final PecaInsumoRepository pecaInsumoRepository;

    public PecaInsumoService(PecaInsumoRepository pecaInsumoRepository) {
        this.pecaInsumoRepository = pecaInsumoRepository;
    }

    public PecaInsumoResponse cadastrar(CriarPecaInsumoRequest request) {
        PecaInsumo item = new PecaInsumo();
        item.setNome(request.nome().strip());
        item.setTipo(request.tipo());
        item.setPrecoAtual(request.precoAtual());

        PecaInsumo itemSalvo = pecaInsumoRepository.save(item);
        return PecaInsumoResponse.fromEntity(itemSalvo);
    }

    @Transactional(readOnly = true)
    public List<PecaInsumoResponse> listar(){
        return pecaInsumoRepository.findAll().stream()
                .map(PecaInsumoResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public PecaInsumoResponse buscarPorId(Long id){
        return pecaInsumoRepository.findById(id)
                .map(PecaInsumoResponse::fromEntity)
                .orElseThrow(() -> new PecaInsumoNaoEncontradoException(id));
    }

    @Transactional
    public PecaInsumoResponse atualizar(Long id, AtualizarPecaInsumoRequest request){
        PecaInsumo pecaInsumo = buscarParaAlteracao(id);
        pecaInsumo.setNome(request.nome().strip());
        pecaInsumo.setTipo(request.tipo());
        pecaInsumo.setPrecoAtual(request.precoAtual());

        return PecaInsumoResponse.fromEntity(pecaInsumo);
    }

    @Transactional
    public void deletar(Long id) {
        PecaInsumo item = buscarParaAlteracao(id);

        if (item.getQuantidadeEstoque() > 0) {
            throw new PecaInsumoComEstoqueException(
                    "A peça ou o insumo ainda possui saldo em estoque."
            );
        }

        try {
            pecaInsumoRepository.delete(item);
            pecaInsumoRepository.flush();
        } catch (DataIntegrityViolationException erro) {
            for (Throwable causa = erro.getCause(); causa != null; causa = causa.getCause()) {
                if (causa instanceof ConstraintViolationException violacao
                        && "item_peca_os_peca_insumo_id_fkey".equals(violacao.getConstraintName())) {
                    throw new PecaInsumoVinculadoAOrdemException(
                            "A peça ou o insumo possui ordens de serviço vinculadas.", erro
                    );
                }
            }

            throw erro;
        }
    }

    @Transactional
    public PecaInsumoResponse registrarEntrada(Long id, int quantidade) {
        PecaInsumo item = buscarParaAlteracao(id);
        long novoSaldo = (long) item.getQuantidadeEstoque() + quantidade;
        if (novoSaldo > Integer.MAX_VALUE) {
            throw new MovimentacaoEstoqueException("A entrada excede o saldo máximo permitido.");
        }

        item.setQuantidadeEstoque((int) novoSaldo);
        return PecaInsumoResponse.fromEntity(item);
    }

    @Transactional
    public PecaInsumoResponse registrarSaida(Long id, int quantidade) {
        PecaInsumo item = buscarParaAlteracao(id);
        int saldo = item.getQuantidadeEstoque();
        if (quantidade > saldo) {
            throw new MovimentacaoEstoqueException("Saldo insuficiente para registrar a saída.");
        }

        item.setQuantidadeEstoque(saldo - quantidade);
        return PecaInsumoResponse.fromEntity(item);
    }

    private PecaInsumo buscarParaAlteracao(Long id) {
        return pecaInsumoRepository.findOneById(id)
                .orElseThrow(() -> new PecaInsumoNaoEncontradoException(id));
    }

}
