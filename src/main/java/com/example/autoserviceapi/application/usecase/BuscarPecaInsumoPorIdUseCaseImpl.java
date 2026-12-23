package com.example.autoserviceapi.application.usecase;

import com.example.autoserviceapi.application.port.in.pecainsumo.BuscarPecaInsumoPorIdUseCase;
import com.example.autoserviceapi.application.port.in.pecainsumo.PecaInsumoDetalhe;
import com.example.autoserviceapi.application.port.out.pecainsumo.BuscarPecaInsumoPort;
import com.example.autoserviceapi.exception.PecaInsumoNaoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BuscarPecaInsumoPorIdUseCaseImpl implements BuscarPecaInsumoPorIdUseCase {

    private final BuscarPecaInsumoPort buscarPecaInsumoPort;

    public BuscarPecaInsumoPorIdUseCaseImpl(BuscarPecaInsumoPort buscarPecaInsumoPort) {
        this.buscarPecaInsumoPort = buscarPecaInsumoPort;
    }

    @Override
    @Transactional(readOnly = true)
    public PecaInsumoDetalhe buscarPorId(Long pecaInsumoId) {
        return buscarPecaInsumoPort.buscarPorId(pecaInsumoId)
                .map(item -> new PecaInsumoDetalhe(
                        item.getId(),
                        item.getNome(),
                        item.getTipo(),
                        item.getPrecoAtual(),
                        item.getQuantidadeEstoque()
                ))
                .orElseThrow(() -> new PecaInsumoNaoEncontradoException(pecaInsumoId));
    }
}
