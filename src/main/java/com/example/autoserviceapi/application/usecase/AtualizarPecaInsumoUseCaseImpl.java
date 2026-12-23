package com.example.autoserviceapi.application.usecase;

import com.example.autoserviceapi.application.port.in.pecainsumo.AtualizarPecaInsumoCommand;
import com.example.autoserviceapi.application.port.in.pecainsumo.AtualizarPecaInsumoUseCase;
import com.example.autoserviceapi.application.port.in.pecainsumo.PecaInsumoDetalhe;
import com.example.autoserviceapi.application.port.out.pecainsumo.BuscarPecaInsumoPort;
import com.example.autoserviceapi.application.port.out.pecainsumo.SalvarPecaInsumoPort;
import com.example.autoserviceapi.domain.PecaInsumo;
import com.example.autoserviceapi.exception.PecaInsumoNaoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AtualizarPecaInsumoUseCaseImpl implements AtualizarPecaInsumoUseCase {

    private final BuscarPecaInsumoPort buscarPecaInsumoPort;
    private final SalvarPecaInsumoPort salvarPecaInsumoPort;

    public AtualizarPecaInsumoUseCaseImpl(
            BuscarPecaInsumoPort buscarPecaInsumoPort,
            SalvarPecaInsumoPort salvarPecaInsumoPort
    ) {
        this.buscarPecaInsumoPort = buscarPecaInsumoPort;
        this.salvarPecaInsumoPort = salvarPecaInsumoPort;
    }

    @Override
    @Transactional
    public PecaInsumoDetalhe atualizar(AtualizarPecaInsumoCommand command) {
        PecaInsumo item = buscarPecaInsumoPort.buscarParaAlteracao(command.pecaInsumoId())
                .orElseThrow(() -> new PecaInsumoNaoEncontradoException(command.pecaInsumoId()));
        item.setNome(command.nome().strip());
        item.setTipo(command.tipo());
        item.setPrecoAtual(command.precoAtual());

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
