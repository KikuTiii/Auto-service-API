package com.example.autoserviceapi.application.usecase;

import com.example.autoserviceapi.application.port.in.servico.ListarServicosUseCase;
import com.example.autoserviceapi.application.port.in.servico.ServicoDetalhe;
import com.example.autoserviceapi.application.port.out.servico.ListarServicosPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ListarServicosUseCaseImpl implements ListarServicosUseCase {

    private final ListarServicosPort listarServicosPort;

    public ListarServicosUseCaseImpl(ListarServicosPort listarServicosPort) {
        this.listarServicosPort = listarServicosPort;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServicoDetalhe> listarServicos() {
        return listarServicosPort.listarPorIdCrescente().stream()
                .map(servico -> new ServicoDetalhe(
                        servico.getId(), servico.getNome(), servico.getPrecoAtual()))
                .toList();
    }
}
