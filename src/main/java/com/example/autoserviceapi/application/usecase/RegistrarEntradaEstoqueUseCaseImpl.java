package com.example.autoserviceapi.application.usecase;

import com.example.autoserviceapi.application.port.in.pecainsumo.MovimentarEstoqueCommand;
import com.example.autoserviceapi.application.port.in.pecainsumo.PecaInsumoDetalhe;
import com.example.autoserviceapi.application.port.in.pecainsumo.RegistrarEntradaEstoqueUseCase;
import com.example.autoserviceapi.application.port.out.pecainsumo.BuscarPecaInsumoPort;
import com.example.autoserviceapi.application.port.out.pecainsumo.SalvarPecaInsumoPort;
import com.example.autoserviceapi.domain.PecaInsumo;
import com.example.autoserviceapi.exception.PecaInsumoNaoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistrarEntradaEstoqueUseCaseImpl implements RegistrarEntradaEstoqueUseCase {

    private final BuscarPecaInsumoPort buscarPecaInsumoPort;
    private final SalvarPecaInsumoPort salvarPecaInsumoPort;

    public RegistrarEntradaEstoqueUseCaseImpl(
            BuscarPecaInsumoPort buscarPecaInsumoPort,
            SalvarPecaInsumoPort salvarPecaInsumoPort
    ) {
        this.buscarPecaInsumoPort = buscarPecaInsumoPort;
        this.salvarPecaInsumoPort = salvarPecaInsumoPort;
    }

    @Override
    @Transactional
    public PecaInsumoDetalhe registrarEntrada(MovimentarEstoqueCommand command) {
        PecaInsumo item = buscarPecaInsumoPort.buscarParaAlteracao(command.pecaInsumoId())
                .orElseThrow(() -> new PecaInsumoNaoEncontradoException(command.pecaInsumoId()));
        item.registrarEntrada(command.quantidade());

        PecaInsumo salvo = salvarPecaInsumoPort.salvar(item);
        return new PecaInsumoDetalhe(
                salvo.getId(),
                salvo.getNome(),
                salvo.getTipo(),
                salvo.getPrecoAtual(),
                salvo.getQuantidadeEstoque()
        );
    }
}
