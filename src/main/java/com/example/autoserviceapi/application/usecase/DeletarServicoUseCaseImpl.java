package com.example.autoserviceapi.application.usecase;

import com.example.autoserviceapi.application.port.in.servico.DeletarServicoUseCase;
import com.example.autoserviceapi.application.port.out.servico.BuscarServicoPort;
import com.example.autoserviceapi.application.port.out.servico.DeletarServicoPort;
import com.example.autoserviceapi.application.port.out.servico.VerificarServicoVinculadoAOrdemPort;
import com.example.autoserviceapi.domain.Servico;
import com.example.autoserviceapi.exception.ServicoNaoEncontradoException;
import com.example.autoserviceapi.exception.ServicoVinculadoAOrdemException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DeletarServicoUseCaseImpl implements DeletarServicoUseCase {

    private final BuscarServicoPort buscarServicoPort;
    private final VerificarServicoVinculadoAOrdemPort verificarServicoVinculadoAOrdemPort;
    private final DeletarServicoPort deletarServicoPort;

    public DeletarServicoUseCaseImpl(
            BuscarServicoPort buscarServicoPort,
            VerificarServicoVinculadoAOrdemPort verificarServicoVinculadoAOrdemPort,
            DeletarServicoPort deletarServicoPort
    ) {
        this.buscarServicoPort = buscarServicoPort;
        this.verificarServicoVinculadoAOrdemPort = verificarServicoVinculadoAOrdemPort;
        this.deletarServicoPort = deletarServicoPort;
    }

    @Override
    @Transactional
    public void deletar(Long servicoId) {
        Servico servico = buscarServicoPort.buscarParaAlteracao(servicoId)
                .orElseThrow(() -> new ServicoNaoEncontradoException(servicoId));
        if (verificarServicoVinculadoAOrdemPort.possuiOrdemServico(servicoId)) {
            throw new ServicoVinculadoAOrdemException(servicoId, null);
        }
        deletarServicoPort.deletar(servico);
    }
}
