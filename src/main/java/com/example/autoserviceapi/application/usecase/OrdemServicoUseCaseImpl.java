package com.example.autoserviceapi.application.usecase;

import com.example.autoserviceapi.application.port.in.cliente.BuscarClienteAtivoPorDocumentoUseCase;
import com.example.autoserviceapi.application.port.in.cliente.BuscarClientePorDocumentoCommand;
import com.example.autoserviceapi.application.port.in.ordemservico.AbrirOrdemServicoCommand;
import com.example.autoserviceapi.application.port.in.ordemservico.AdicionarPecaOrdemServicoCommand;
import com.example.autoserviceapi.application.port.in.ordemservico.FinalizarExecucaoOrdemServicoCommand;
import com.example.autoserviceapi.application.port.in.ordemservico.OrdemServicoResultado;
import com.example.autoserviceapi.application.port.in.ordemservico.OrdemServicoUseCase;
import com.example.autoserviceapi.application.port.out.ordemservico.ItemPecaOrdemServicoPort;
import com.example.autoserviceapi.application.port.out.ordemservico.ItemServicoOrdemServicoPort;
import com.example.autoserviceapi.application.port.out.ordemservico.OrdemServicoPersistencePort;
import com.example.autoserviceapi.application.port.out.pecainsumo.BuscarPecaInsumoPort;
import com.example.autoserviceapi.application.port.out.pecainsumo.SalvarPecaInsumoPort;
import com.example.autoserviceapi.application.port.out.veiculo.BuscarVeiculoPorIdPort;
import com.example.autoserviceapi.domain.ItemPecaOs;
import com.example.autoserviceapi.domain.ItemServicoOs;
import com.example.autoserviceapi.domain.OrdemServico;
import com.example.autoserviceapi.domain.PecaInsumo;
import com.example.autoserviceapi.domain.Servico;
import com.example.autoserviceapi.domain.Veiculo;
import com.example.autoserviceapi.exception.AberturaOrdemInvalidaException;
import com.example.autoserviceapi.exception.ClienteNaoAutorizadoException;
import com.example.autoserviceapi.exception.OrdemServicoNaoEncontradaException;
import com.example.autoserviceapi.exception.PecaInsumoNaoEncontradoException;
import com.example.autoserviceapi.exception.ServicoNaoEncontradoException;
import com.example.autoserviceapi.exception.TransicaoOrdemServicoInvalidaException;
import com.example.autoserviceapi.exception.VeiculoNaoEncontradoException;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class OrdemServicoUseCaseImpl implements OrdemServicoUseCase {

    private final BuscarClienteAtivoPorDocumentoUseCase buscarClienteAtivoPorDocumentoUseCase;
    private final BuscarVeiculoPorIdPort buscarVeiculoPorIdPort;
    private final BuscarPecaInsumoPort buscarPecaInsumoPort;
    private final SalvarPecaInsumoPort salvarPecaInsumoPort;
    private final OrdemServicoPersistencePort ordemServicoPersistencePort;
    private final ItemServicoOrdemServicoPort itemServicoOrdemServicoPort;
    private final ItemPecaOrdemServicoPort itemPecaOrdemServicoPort;

    public OrdemServicoUseCaseImpl(
            BuscarClienteAtivoPorDocumentoUseCase buscarClienteAtivoPorDocumentoUseCase,
            BuscarVeiculoPorIdPort buscarVeiculoPorIdPort,
            BuscarPecaInsumoPort buscarPecaInsumoPort,
            SalvarPecaInsumoPort salvarPecaInsumoPort,
            OrdemServicoPersistencePort ordemServicoPersistencePort,
            ItemServicoOrdemServicoPort itemServicoOrdemServicoPort,
            ItemPecaOrdemServicoPort itemPecaOrdemServicoPort
    ) {
        this.buscarClienteAtivoPorDocumentoUseCase = buscarClienteAtivoPorDocumentoUseCase;
        this.buscarVeiculoPorIdPort = buscarVeiculoPorIdPort;
        this.buscarPecaInsumoPort = buscarPecaInsumoPort;
        this.salvarPecaInsumoPort = salvarPecaInsumoPort;
        this.ordemServicoPersistencePort = ordemServicoPersistencePort;
        this.itemServicoOrdemServicoPort = itemServicoOrdemServicoPort;
        this.itemPecaOrdemServicoPort = itemPecaOrdemServicoPort;
    }

    @Override
    public OrdemServicoResultado abrir(AbrirOrdemServicoCommand command) {
        Long clienteId = buscarClienteAtivoPorDocumentoUseCase.buscarClienteId(
                new BuscarClientePorDocumentoCommand(command.tipoDocumento(), command.documento()));
        Veiculo veiculo = buscarVeiculoPorIdPort.buscarPorId(command.veiculoId())
                .orElseThrow(() -> new VeiculoNaoEncontradoException(command.veiculoId()));

        if (!clienteId.equals(veiculo.getCliente().getId())) {
            throw new AberturaOrdemInvalidaException("O veículo não está cadastrado para esse cliente.");
        }

        List<Servico> servicos = buscarServicos(command.servicoIds());
        OrdemServico ordem = ordemServicoPersistencePort.salvar(new OrdemServico(veiculo));
        List<ItemServicoOs> itens = itemServicoOrdemServicoPort.salvarTodos(servicos.stream()
                .map(servico -> new ItemServicoOs(ordem, servico))
                .toList());

        return resposta(ordem, itens);
    }

    @Override
    public OrdemServicoResultado iniciarDiagnostico(Long id) {
        OrdemServico ordem = buscarOrdemParaAlteracao(id);
        ordem.iniciarDiagnostico();
        ordem = ordemServicoPersistencePort.salvar(ordem);
        return resposta(ordem, buscarItensServico(id));
    }

    @Override
    public OrdemServicoResultado concluirDiagnostico(Long id) {
        OrdemServico ordem = buscarOrdemParaAlteracao(id);
        ordem.concluirDiagnostico();
        ordem = ordemServicoPersistencePort.salvar(ordem);
        return resposta(ordem, buscarItensServico(id));
    }

    @Override
    public OrdemServicoResultado aprovarOrcamento(Long id, Long clienteId) {
        OrdemServico ordem = buscarOrdemParaAlteracao(id);
        validarTitularidade(ordem, clienteId);
        ordem.validarPodeAprovarOrcamento();

        List<ItemPecaOs> itensPeca = itemPecaOrdemServicoPort.buscarPorOrdens(List.of(id)).stream()
                .sorted((a, b) -> a.getPecaInsumo().getId().compareTo(b.getPecaInsumo().getId()))
                .toList();
        List<PecaInsumo> pecasBloqueadas = itensPeca.stream()
                .map(item -> buscarPecaInsumoPort.buscarParaAlteracao(item.getPecaInsumo().getId())
                        .orElseThrow(() -> new PecaInsumoNaoEncontradoException(item.getPecaInsumo().getId())))
                .toList();

        for (int i = 0; i < itensPeca.size(); i++) {
            pecasBloqueadas.get(i).validarSaida(itensPeca.get(i).getQuantidade());
        }
        for (int i = 0; i < itensPeca.size(); i++) {
            pecasBloqueadas.get(i).registrarSaida(itensPeca.get(i).getQuantidade());
            salvarPecaInsumoPort.salvar(pecasBloqueadas.get(i));
        }
        ordem.aprovarOrcamento();
        ordem = ordemServicoPersistencePort.salvar(ordem);

        return resposta(ordem, buscarItensServico(id));
    }

    @Override
    public OrdemServicoResultado rejeitarOrcamento(Long id, Long clienteId) {
        OrdemServico ordem = buscarOrdemParaAlteracao(id);
        validarTitularidade(ordem, clienteId);
        ordem.rejeitarOrcamento();
        ordem = ordemServicoPersistencePort.salvar(ordem);
        return resposta(ordem, buscarItensServico(id));
    }

    @Override
    public OrdemServicoResultado finalizarExecucao(FinalizarExecucaoOrdemServicoCommand command) {
        Long id = command.ordemServicoId();
        OrdemServico ordem = buscarOrdemParaAlteracao(id);
        ordem.validarPodeFinalizarExecucao();
        List<ItemServicoOs> itensServico = buscarItensServico(id);
        List<Long> idsInformados = command.servicos().stream()
                .map(FinalizarExecucaoOrdemServicoCommand.DuracaoServico::itemServicoId)
                .toList();
        List<Long> idsDaOrdem = itensServico.stream().map(ItemServicoOs::getId).toList();
        if (idsInformados.size() != new HashSet<>(idsInformados).size()
                || !new HashSet<>(idsInformados).equals(new HashSet<>(idsDaOrdem))) {
            throw new TransicaoOrdemServicoInvalidaException(
                    "Informe exatamente uma duração para cada serviço desta OS.");
        }
        Map<Long, Integer> duracoesPorItem = command.servicos().stream().collect(Collectors.toMap(
                FinalizarExecucaoOrdemServicoCommand.DuracaoServico::itemServicoId,
                FinalizarExecucaoOrdemServicoCommand.DuracaoServico::duracaoMinutos));
        itensServico.forEach(item -> item.registrarDuracaoExecucao(duracoesPorItem.get(item.getId())));
        ordem.finalizarExecucao();
        itemServicoOrdemServicoPort.salvarTodos(itensServico);
        ordem = ordemServicoPersistencePort.salvar(ordem);
        return resposta(ordem, itensServico);
    }

    @Override
    public OrdemServicoResultado registrarEntrega(Long id) {
        OrdemServico ordem = buscarOrdemParaAlteracao(id);
        ordem.registrarEntrega();
        ordem = ordemServicoPersistencePort.salvar(ordem);
        return resposta(ordem, buscarItensServico(id));
    }

    @Override
    public OrdemServicoResultado adicionarPeca(AdicionarPecaOrdemServicoCommand command) {
        Long ordemId = command.ordemServicoId();
        OrdemServico ordem = buscarOrdemParaAlteracao(ordemId);
        PecaInsumo peca = buscarPecaInsumoPort.buscarParaAlteracao(command.pecaInsumoId())
                .orElseThrow(() -> new PecaInsumoNaoEncontradoException(command.pecaInsumoId()));

        if (itemPecaOrdemServicoPort.existePorOrdemEPeca(ordemId, peca.getId())) {
            throw new TransicaoOrdemServicoInvalidaException(
                    "A peça ou insumo já está incluída na OS. Envie uma única inclusão por peça."
            );
        }

        ordem.adicionarPeca(peca, command.quantidade());
        List<ItemPecaOs> itensPeca = ordem.getItensPeca();
        itemPecaOrdemServicoPort.salvar(itensPeca.get(itensPeca.size() - 1));
        return resposta(ordem, buscarItensServico(ordemId));
    }

    @Override
    public OrdemServicoResultado buscarPorId(Long id, Long clienteId) {
        OrdemServico ordem = ordemServicoPersistencePort.buscarPorId(id)
                .orElseThrow(() -> new OrdemServicoNaoEncontradaException(id));
        if (clienteId != null && !clienteId.equals(ordem.getCliente().getId())) {
            throw new ClienteNaoAutorizadoException();
        }
        return resposta(ordem, buscarItensServico(id));
    }

    @Override
    public List<OrdemServicoResultado> listar(Long clienteId) {
        List<OrdemServico> ordens = ordemServicoPersistencePort.listarPorIdCrescente();
        if (clienteId != null) {
            ordens = ordens.stream()
                    .filter(ordem -> clienteId.equals(ordem.getCliente().getId()))
                    .toList();
        }
        if (ordens.isEmpty()) {
            return List.of();
        }

        List<Long> ids = ordens.stream().map(OrdemServico::getId).toList();
        Map<Long, List<ItemServicoOs>> itensPorOrdem = itemServicoOrdemServicoPort.buscarPorOrdens(ids).stream()
                .collect(Collectors.groupingBy(item -> item.getOrdemServico().getId()));
        Map<Long, List<ItemPecaOs>> pecasPorOrdem = itemPecaOrdemServicoPort.buscarPorOrdens(ids).stream()
                .collect(Collectors.groupingBy(item -> item.getOrdemServico().getId()));

        return ordens.stream()
                .map(ordem -> resultado(
                        ordem,
                        itensPorOrdem.getOrDefault(ordem.getId(), List.of()),
                        pecasPorOrdem.getOrDefault(ordem.getId(), List.of())))
                .toList();
    }

    private OrdemServicoResultado resposta(OrdemServico ordem, List<ItemServicoOs> itensServico) {
        List<ItemPecaOs> itensPeca = itemPecaOrdemServicoPort.buscarPorOrdens(List.of(ordem.getId()));
        return resultado(ordem, itensServico, itensPeca);
    }

    private OrdemServicoResultado resultado(
            OrdemServico ordem,
            List<ItemServicoOs> itensServico,
            List<ItemPecaOs> itensPeca
    ) {
        BigDecimal valorServicos = itensServico.stream()
                .map(ItemServicoOs::getPrecoUnitarioAplicado)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal valorPecas = itensPeca.stream()
                .map(item -> item.getPrecoUnitarioAplicado().multiply(BigDecimal.valueOf(item.getQuantidade())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new OrdemServicoResultado(
                ordem.getId(),
                ordem.getCliente().getId(),
                ordem.getVeiculo().getId(),
                ordem.getStatus(),
                ordem.getDataSolicitacao(),
                ordem.getInicioExecucao(),
                ordem.getFimExecucao(),
                ordem.getDataEntrega(),
                valorServicos.add(valorPecas),
                itensServico.stream()
                        .map(item -> new OrdemServicoResultado.ServicoResultado(
                                item.getServico().getId(),
                                item.getServico().getNome(),
                                item.getPrecoUnitarioAplicado(),
                                item.getDuracaoExecucaoMinutos()))
                        .toList(),
                itensPeca.stream()
                        .map(item -> new OrdemServicoResultado.PecaResultado(
                                item.getPecaInsumo().getId(),
                                item.getPecaInsumo().getNome(),
                                item.getQuantidade(),
                                item.getPrecoUnitarioAplicado(),
                                item.getPrecoUnitarioAplicado().multiply(BigDecimal.valueOf(item.getQuantidade()))))
                        .toList()
        );
    }

    private OrdemServico buscarOrdemParaAlteracao(Long id) {
        return ordemServicoPersistencePort.buscarParaAlteracao(id)
                .orElseThrow(() -> new OrdemServicoNaoEncontradaException(id));
    }

    private void validarTitularidade(OrdemServico ordem, Long clienteId) {
        if (clienteId == null || !ordem.getCliente().getId().equals(clienteId)) {
            throw new ClienteNaoAutorizadoException();
        }
    }

    private List<ItemServicoOs> buscarItensServico(Long id) {
        return itemServicoOrdemServicoPort.buscarPorOrdens(List.of(id));
    }

    private List<Servico> buscarServicos(List<Long> ids) {
        if (ids.isEmpty() || new HashSet<>(ids).size() != ids.size()) {
            throw new AberturaOrdemInvalidaException("Informe pelo menos um serviço e evite IDs repetidos.");
        }

        Map<Long, Servico> servicosPorId = itemServicoOrdemServicoPort.buscarServicosPorIds(ids).stream()
                .collect(Collectors.toMap(Servico::getId, Function.identity()));

        return ids.stream().map(id -> {
            Servico servico = servicosPorId.get(id);
            if (servico == null) {
                throw new ServicoNaoEncontradoException(id);
            }
            return servico;
        }).toList();
    }
}
