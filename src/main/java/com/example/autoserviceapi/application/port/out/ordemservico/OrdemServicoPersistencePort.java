package com.example.autoserviceapi.application.port.out.ordemservico;

import com.example.autoserviceapi.domain.OrdemServico;

import java.util.List;
import java.util.Optional;

public interface OrdemServicoPersistencePort {

    Optional<OrdemServico> buscarPorId(Long id);

    Optional<OrdemServico> buscarParaAlteracao(Long id);

    List<OrdemServico> listarPorIdCrescente();

    OrdemServico salvar(OrdemServico ordemServico);
}
