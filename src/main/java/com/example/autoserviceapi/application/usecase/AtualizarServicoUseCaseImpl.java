package com.example.autoserviceapi.application.usecase;

import com.example.autoserviceapi.application.port.in.servico.AtualizarServicoCommand;
import com.example.autoserviceapi.application.port.in.servico.AtualizarServicoUseCase;
import com.example.autoserviceapi.application.port.in.servico.ServicoDetalhe;
import com.example.autoserviceapi.application.port.out.servico.BuscarServicoPort;
import com.example.autoserviceapi.application.port.out.servico.SalvarServicoPort;
import com.example.autoserviceapi.domain.Servico;
import com.example.autoserviceapi.exception.ServicoNaoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AtualizarServicoUseCaseImpl implements AtualizarServicoUseCase {

    private final BuscarServicoPort buscarServicoPort;
    private final SalvarServicoPort salvarServicoPort;

    public AtualizarServicoUseCaseImpl(
            BuscarServicoPort buscarServicoPort,
            SalvarServicoPort salvarServicoPort
    ) {
        this.buscarServicoPort = buscarServicoPort;
        this.salvarServicoPort = salvarServicoPort;
    }

    @Override
    @Transactional
    public ServicoDetalhe atualizar(AtualizarServicoCommand command) {
        Servico servico = buscarServicoPort.buscarParaAlteracao(command.servicoId())
                .orElseThrow(() -> new ServicoNaoEncontradoException(command.servicoId()));
        servico.setNome(command.nome().strip());
        servico.setPrecoAtual(command.precoAtual());

        Servico salvo = salvarServicoPort.salvar(servico);
        return new ServicoDetalhe(salvo.getId(), salvo.getNome(), salvo.getPrecoAtual());
    }
}
