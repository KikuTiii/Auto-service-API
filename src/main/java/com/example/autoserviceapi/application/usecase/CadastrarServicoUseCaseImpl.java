package com.example.autoserviceapi.application.usecase;

import com.example.autoserviceapi.application.port.in.servico.CadastrarServicoCommand;
import com.example.autoserviceapi.application.port.in.servico.CadastrarServicoUseCase;
import com.example.autoserviceapi.application.port.in.servico.ServicoDetalhe;
import com.example.autoserviceapi.application.port.out.servico.SalvarServicoPort;
import com.example.autoserviceapi.domain.Servico;
import org.springframework.stereotype.Service;

@Service
public class CadastrarServicoUseCaseImpl implements CadastrarServicoUseCase {

    private final SalvarServicoPort salvarServicoPort;

    public CadastrarServicoUseCaseImpl(SalvarServicoPort salvarServicoPort) {
        this.salvarServicoPort = salvarServicoPort;
    }

    @Override
    public ServicoDetalhe cadastrar(CadastrarServicoCommand command) {
        Servico servico = new Servico();
        servico.setNome(command.nome().strip());
        servico.setPrecoAtual(command.precoAtual());

        Servico salvo = salvarServicoPort.salvar(servico);
        return paraDetalhe(salvo);
    }

    private ServicoDetalhe paraDetalhe(Servico servico) {
        return new ServicoDetalhe(servico.getId(), servico.getNome(), servico.getPrecoAtual());
    }
}
