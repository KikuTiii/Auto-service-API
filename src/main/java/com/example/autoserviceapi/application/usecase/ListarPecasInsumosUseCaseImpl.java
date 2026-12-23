package com.example.autoserviceapi.application.usecase;

import com.example.autoserviceapi.application.port.in.pecainsumo.ListarPecasInsumosUseCase;
import com.example.autoserviceapi.application.port.in.pecainsumo.PecaInsumoDetalhe;
import com.example.autoserviceapi.application.port.out.pecainsumo.ListarPecasInsumosPort;

import java.util.List;

public class ListarPecasInsumosUseCaseImpl implements ListarPecasInsumosUseCase {

    private final ListarPecasInsumosPort listarPecasInsumosPort;

    public ListarPecasInsumosUseCaseImpl(ListarPecasInsumosPort listarPecasInsumosPort) {
        this.listarPecasInsumosPort = listarPecasInsumosPort;
    }

    @Override
    public List<PecaInsumoDetalhe> listar() {
        return listarPecasInsumosPort.listarPorIdCrescente().stream()
                .map(item -> new PecaInsumoDetalhe(
                        item.getId(),
                        item.getNome(),
                        item.getTipo(),
                        item.getPrecoAtual(),
                        item.getQuantidadeEstoque()
                ))
                .toList();
    }
}
