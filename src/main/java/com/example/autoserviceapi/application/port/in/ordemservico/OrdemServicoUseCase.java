package com.example.autoserviceapi.application.port.in.ordemservico;

import java.util.List;

public interface OrdemServicoUseCase {

    OrdemServicoResultado abrir(AbrirOrdemServicoCommand command);

    OrdemServicoResultado iniciarDiagnostico(Long id);

    OrdemServicoResultado concluirDiagnostico(Long id);

    OrdemServicoResultado aprovarOrcamento(Long id, Long clienteId);

    OrdemServicoResultado rejeitarOrcamento(Long id, Long clienteId);

    OrdemServicoResultado finalizarExecucao(FinalizarExecucaoOrdemServicoCommand command);

    OrdemServicoResultado registrarEntrega(Long id);

    OrdemServicoResultado adicionarPeca(AdicionarPecaOrdemServicoCommand command);

    OrdemServicoResultado buscarPorId(Long id, Long clienteId);

    List<OrdemServicoResultado> listar(Long clienteId);
}
