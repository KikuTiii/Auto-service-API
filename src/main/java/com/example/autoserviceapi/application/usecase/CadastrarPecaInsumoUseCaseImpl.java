package com.example.autoserviceapi.application.usecase;

import com.example.autoserviceapi.application.port.in.pecainsumo.CadastrarPecaInsumoCommand;
import com.example.autoserviceapi.application.port.in.pecainsumo.CadastrarPecaInsumoUseCase;
import com.example.autoserviceapi.application.port.in.pecainsumo.PecaInsumoDetalhe;
import com.example.autoserviceapi.application.port.out.pecainsumo.SalvarPecaInsumoPort;
import com.example.autoserviceapi.domain.PecaInsumo;
import org.springframework.stereotype.Service;

@Service
public class CadastrarPecaInsumoUseCaseImpl implements CadastrarPecaInsumoUseCase {

    private final SalvarPecaInsumoPort salvarPecaInsumoPort;

    public CadastrarPecaInsumoUseCaseImpl(SalvarPecaInsumoPort salvarPecaInsumoPort) {
        this.salvarPecaInsumoPort = salvarPecaInsumoPort;
    }

    @Override
    public PecaInsumoDetalhe cadastrar(CadastrarPecaInsumoCommand command) {
        PecaInsumo item = new PecaInsumo();
        item.setNome(command.nome().strip());
        item.setTipo(command.tipo());
        item.setPrecoAtual(command.precoAtual());

        PecaInsumo salvo = salvarPecaInsumoPort.salvar(item);
        return paraDetalhe(salvo);
    }

    private PecaInsumoDetalhe paraDetalhe(PecaInsumo item) {
        return new PecaInsumoDetalhe(
                item.getId(),
                item.getNome(),
                item.getTipo(),
                item.getPrecoAtual(),
                item.getQuantidadeEstoque()
        );
    }
}
