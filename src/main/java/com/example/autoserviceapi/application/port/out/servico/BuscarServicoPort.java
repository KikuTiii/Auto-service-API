package com.example.autoserviceapi.application.port.out.servico;

import com.example.autoserviceapi.domain.Servico;

import java.util.Optional;

public interface BuscarServicoPort {

    Optional<Servico> buscarPorId(Long servicoId);

    Optional<Servico> buscarParaAlteracao(Long servicoId);
}
