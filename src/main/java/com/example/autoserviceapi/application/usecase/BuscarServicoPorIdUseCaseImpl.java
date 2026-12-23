package com.example.autoserviceapi.application.usecase;

import com.example.autoserviceapi.application.port.in.servico.BuscarServicoPorIdUseCase;
import com.example.autoserviceapi.application.port.in.servico.ServicoDetalhe;
import com.example.autoserviceapi.application.port.out.servico.BuscarServicoPort;
import com.example.autoserviceapi.exception.ServicoNaoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BuscarServicoPorIdUseCaseImpl implements BuscarServicoPorIdUseCase {

    private final BuscarServicoPort buscarServicoPort;

    public BuscarServicoPorIdUseCaseImpl(BuscarServicoPort buscarServicoPort) {
        this.buscarServicoPort = buscarServicoPort;
    }

    @Override
    @Transactional(readOnly = true)
    public ServicoDetalhe buscarPorId(Long servicoId) {
        return buscarServicoPort.buscarPorId(servicoId)
                .map(servico -> new ServicoDetalhe(
                        servico.getId(), servico.getNome(), servico.getPrecoAtual()))
                .orElseThrow(() -> new ServicoNaoEncontradoException(servicoId));
    }
}
