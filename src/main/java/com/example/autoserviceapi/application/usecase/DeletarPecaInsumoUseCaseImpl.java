package com.example.autoserviceapi.application.usecase;

import com.example.autoserviceapi.application.port.in.pecainsumo.DeletarPecaInsumoUseCase;
import com.example.autoserviceapi.application.port.out.pecainsumo.BuscarPecaInsumoPort;
import com.example.autoserviceapi.application.port.out.pecainsumo.DeletarPecaInsumoPort;
import com.example.autoserviceapi.application.port.out.pecainsumo.VerificarPecaInsumoVinculadoAOrdemPort;
import com.example.autoserviceapi.domain.PecaInsumo;
import com.example.autoserviceapi.exception.PecaInsumoComEstoqueException;
import com.example.autoserviceapi.exception.PecaInsumoNaoEncontradoException;
import com.example.autoserviceapi.exception.PecaInsumoVinculadoAOrdemException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DeletarPecaInsumoUseCaseImpl implements DeletarPecaInsumoUseCase {

    private final BuscarPecaInsumoPort buscarPecaInsumoPort;
    private final VerificarPecaInsumoVinculadoAOrdemPort verificarPecaInsumoVinculadoAOrdemPort;
    private final DeletarPecaInsumoPort deletarPecaInsumoPort;

    public DeletarPecaInsumoUseCaseImpl(
            BuscarPecaInsumoPort buscarPecaInsumoPort,
            VerificarPecaInsumoVinculadoAOrdemPort verificarPecaInsumoVinculadoAOrdemPort,
            DeletarPecaInsumoPort deletarPecaInsumoPort
    ) {
        this.buscarPecaInsumoPort = buscarPecaInsumoPort;
        this.verificarPecaInsumoVinculadoAOrdemPort = verificarPecaInsumoVinculadoAOrdemPort;
        this.deletarPecaInsumoPort = deletarPecaInsumoPort;
    }

    @Override
    @Transactional
    public void deletar(Long pecaInsumoId) {
        PecaInsumo item = buscarPecaInsumoPort.buscarParaAlteracao(pecaInsumoId)
                .orElseThrow(() -> new PecaInsumoNaoEncontradoException(pecaInsumoId));
        if (item.getQuantidadeEstoque() > 0) {
            throw new PecaInsumoComEstoqueException(
                    "A peça ou o insumo ainda possui saldo em estoque.");
        }
        if (verificarPecaInsumoVinculadoAOrdemPort.possuiOrdemServico(pecaInsumoId)) {
            throw new PecaInsumoVinculadoAOrdemException(
                    "A peça ou o insumo possui ordens de serviço vinculadas.", null);
        }
        deletarPecaInsumoPort.deletar(item);
    }
}
