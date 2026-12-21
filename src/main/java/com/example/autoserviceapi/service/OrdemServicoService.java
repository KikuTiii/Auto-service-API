package com.example.autoserviceapi.service;

import com.example.autoserviceapi.domain.ItemServicoOs;
import com.example.autoserviceapi.domain.ItemPecaOs;
import com.example.autoserviceapi.domain.OrdemServico;
import com.example.autoserviceapi.domain.PecaInsumo;
import com.example.autoserviceapi.domain.Servico;
import com.example.autoserviceapi.domain.Veiculo;
import com.example.autoserviceapi.dto.ordemservico.AbrirOrdemServicoRequest;
import com.example.autoserviceapi.dto.ordemservico.AdicionarPecaOrdemServicoRequest;
import com.example.autoserviceapi.dto.ordemservico.DecisaoOrcamentoRequest;
import com.example.autoserviceapi.dto.ordemservico.FinalizarExecucaoRequest;
import com.example.autoserviceapi.dto.ordemservico.OrdemServicoResponse;
import com.example.autoserviceapi.application.port.in.cliente.BuscarClienteAtivoPorDocumentoUseCase;
import com.example.autoserviceapi.application.port.in.cliente.BuscarClientePorDocumentoCommand;
import com.example.autoserviceapi.exception.AberturaOrdemInvalidaException;
import com.example.autoserviceapi.exception.ClienteNaoAutorizadoException;
import com.example.autoserviceapi.exception.OrdemServicoNaoEncontradaException;
import com.example.autoserviceapi.exception.PecaInsumoNaoEncontradoException;
import com.example.autoserviceapi.exception.TransicaoOrdemServicoInvalidaException;
import com.example.autoserviceapi.exception.ServicoNaoEncontradoException;
import com.example.autoserviceapi.exception.VeiculoNaoEncontradoException;
import com.example.autoserviceapi.repository.ItemServicoOsRepository;
import com.example.autoserviceapi.repository.ItemPecaOsRepository;
import com.example.autoserviceapi.repository.OrdemServicoRepository;
import com.example.autoserviceapi.repository.ServicoRepository;
import com.example.autoserviceapi.repository.VeiculoRepository;
import com.example.autoserviceapi.repository.PecaInsumoRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class OrdemServicoService {

    @PersistenceContext
    private EntityManager entityManager;

    private final BuscarClienteAtivoPorDocumentoUseCase buscarClienteAtivoPorDocumentoUseCase;
    private final VeiculoRepository veiculoRepository;
    private final ServicoRepository servicoRepository;
    private final OrdemServicoRepository ordemServicoRepository;
    private final ItemServicoOsRepository itemServicoOsRepository;
    private final ItemPecaOsRepository itemPecaOsRepository;
    private final PecaInsumoRepository pecaInsumoRepository;

    public OrdemServicoService(
            BuscarClienteAtivoPorDocumentoUseCase buscarClienteAtivoPorDocumentoUseCase,
            VeiculoRepository veiculoRepository,
            ServicoRepository servicoRepository,
            OrdemServicoRepository ordemServicoRepository,
            ItemServicoOsRepository itemServicoOsRepository,
            ItemPecaOsRepository itemPecaOsRepository,
            PecaInsumoRepository pecaInsumoRepository
    ) {
        this.buscarClienteAtivoPorDocumentoUseCase = buscarClienteAtivoPorDocumentoUseCase;
        this.veiculoRepository = veiculoRepository;
        this.servicoRepository = servicoRepository;
        this.ordemServicoRepository = ordemServicoRepository;
        this.itemServicoOsRepository = itemServicoOsRepository;
        this.itemPecaOsRepository = itemPecaOsRepository;
        this.pecaInsumoRepository = pecaInsumoRepository;
    }

    @Transactional
    public OrdemServicoResponse abrir(AbrirOrdemServicoRequest request) {
        Long clienteId = buscarClienteAtivoPorDocumentoUseCase.buscarClienteId(
                new BuscarClientePorDocumentoCommand(request.tipoDocumento(), request.documento()));
        Veiculo veiculo = veiculoRepository.findById(request.veiculoId())
                .orElseThrow(() -> new VeiculoNaoEncontradoException(request.veiculoId()));

        if (!clienteId.equals(veiculo.getCliente().getId())) {
            throw new AberturaOrdemInvalidaException("O veículo não está cadastrado para esse cliente.");
        }

        List<Servico> servicos = buscarServicos(request.servicoIds());
        OrdemServico ordem = ordemServicoRepository.save(new OrdemServico(veiculo));
        List<ItemServicoOs> itens = itemServicoOsRepository.saveAll(servicos.stream()
                .map(servico -> new ItemServicoOs(ordem, servico))
                .toList());

        return resposta(ordem, itens);
    }

    @Transactional
    public OrdemServicoResponse iniciarDiagnostico(Long id){
        OrdemServico ordemServico = ordemServicoRepository.findOneById(id)
                .orElseThrow(()-> new OrdemServicoNaoEncontradaException(id));

        ordemServico.iniciarDiagnostico();

        return resposta(ordemServico, itemServicoOsRepository.buscarPorOrdens(List.of(id)));
    }

    @Transactional
    public OrdemServicoResponse concluirDiagnostico(Long id) {
        OrdemServico ordem = buscarOrdemParaAlteracao(id);
        ordem.concluirDiagnostico();
        return resposta(ordem, itemServicoOsRepository.buscarPorOrdens(List.of(id)));
    }

    @Transactional
    public OrdemServicoResponse aprovarOrcamento(Long id, Long clienteId) {
        OrdemServico ordem = buscarOrdemParaAlteracao(id);
        validarTitularidade(ordem, clienteId);
        ordem.validarPodeAprovarOrcamento();

        List<ItemPecaOs> itensPeca = itemPecaOsRepository.buscarPorOrdens(List.of(id)).stream()
                .sorted((a, b) -> a.getPecaInsumo().getId().compareTo(b.getPecaInsumo().getId()))
                .toList();

        List<PecaInsumo> pecasBloqueadas = itensPeca.stream()
                .map(item -> pecaInsumoRepository.findOneById(item.getPecaInsumo().getId())
                        .map(peca -> {
                            entityManager.refresh(peca, LockModeType.PESSIMISTIC_WRITE);
                            return peca;
                        })
                        .orElseThrow(() -> new PecaInsumoNaoEncontradoException(item.getPecaInsumo().getId())))
                .toList();

        for (int i = 0; i < itensPeca.size(); i++) {
            pecasBloqueadas.get(i).validarSaida(itensPeca.get(i).getQuantidade());
        }
        for (int i = 0; i < itensPeca.size(); i++) {
            pecasBloqueadas.get(i).registrarSaida(itensPeca.get(i).getQuantidade());
        }
        ordem.aprovarOrcamento();

        return resposta(ordem, itemServicoOsRepository.buscarPorOrdens(List.of(id)));
    }

    @Transactional
    public OrdemServicoResponse rejeitarOrcamento(Long id, Long clienteId) {
        OrdemServico ordem = buscarOrdemParaAlteracao(id);
        validarTitularidade(ordem, clienteId);
        ordem.rejeitarOrcamento();
        return resposta(ordem, itemServicoOsRepository.buscarPorOrdens(List.of(id)));
    }

    @Transactional
    public OrdemServicoResponse finalizarExecucao(Long id, FinalizarExecucaoRequest request) {
        OrdemServico ordem = buscarOrdemParaAlteracao(id);
        ordem.validarPodeFinalizarExecucao();
        List<ItemServicoOs> itensServico = itemServicoOsRepository.buscarPorOrdens(List.of(id));
        List<Long> idsInformados = request.servicos().stream()
                .map(FinalizarExecucaoRequest.DuracaoServicoRequest::itemServicoId).toList();
        List<Long> idsDaOrdem = itensServico.stream().map(ItemServicoOs::getId).toList();
        if (idsInformados.size() != new HashSet<>(idsInformados).size()
                || !new HashSet<>(idsInformados).equals(new HashSet<>(idsDaOrdem))) {
            throw new TransicaoOrdemServicoInvalidaException(
                    "Informe exatamente uma duração para cada serviço desta OS.");
        }
        Map<Long, Integer> duracoesPorItem = request.servicos().stream().collect(Collectors.toMap(
                FinalizarExecucaoRequest.DuracaoServicoRequest::itemServicoId,
                FinalizarExecucaoRequest.DuracaoServicoRequest::duracaoMinutos));
        itensServico.forEach(item -> item.registrarDuracaoExecucao(duracoesPorItem.get(item.getId())));
        ordem.finalizarExecucao();
        return resposta(ordem, itensServico);
    }

    @Transactional
    public OrdemServicoResponse registrarEntrega(Long id) {
        OrdemServico ordem = buscarOrdemParaAlteracao(id);
        ordem.registrarEntrega();
        return resposta(ordem, itemServicoOsRepository.buscarPorOrdens(List.of(id)));
    }

    @Transactional
    public OrdemServicoResponse adicionarPeca(Long ordemId, AdicionarPecaOrdemServicoRequest request) {
        OrdemServico ordem = ordemServicoRepository.findOneById(ordemId)
                .orElseThrow(() -> new OrdemServicoNaoEncontradaException(ordemId));
        PecaInsumo peca = pecaInsumoRepository.findOneById(request.pecaInsumoId())
                .orElseThrow(() -> new PecaInsumoNaoEncontradoException(request.pecaInsumoId()));

        if (itemPecaOsRepository.existsByOrdemServicoIdAndPecaInsumoId(ordemId, peca.getId())) {
            throw new TransicaoOrdemServicoInvalidaException(
                    "A peça ou insumo já está incluída na OS. Envie uma única inclusão por peça."
            );
        }

        ordem.adicionarPeca(peca, request.quantidade());
        itemPecaOsRepository.save(ordem.getItensPeca().get(ordem.getItensPeca().size() - 1));
        return resposta(ordem, itemServicoOsRepository.buscarPorOrdens(List.of(ordemId)));
    }

    @Transactional(readOnly = true)
    public OrdemServicoResponse buscarPorId(Long id, Long clienteId) {
        OrdemServico ordem = ordemServicoRepository.findById(id)
                .orElseThrow(() -> new OrdemServicoNaoEncontradaException(id));
        if (clienteId != null && !clienteId.equals(ordem.getCliente().getId()))
            throw new ClienteNaoAutorizadoException();
        return resposta(ordem, itemServicoOsRepository.buscarPorOrdens(List.of(id)));
    }

    @Transactional(readOnly = true)
    public List<OrdemServicoResponse> listar(Long clienteId) {
        List<OrdemServico> ordens = ordemServicoRepository.findAll(Sort.by("id"));
        if (clienteId != null) ordens = ordens.stream()
                .filter(ordem -> clienteId.equals(ordem.getCliente().getId())).toList();
        if (ordens.isEmpty()) {
            return List.of();
        }

        List<Long> ids = ordens.stream().map(OrdemServico::getId).toList();
        Map<Long, List<ItemServicoOs>> itensPorOrdem = itemServicoOsRepository.buscarPorOrdens(ids).stream()
                .collect(Collectors.groupingBy(item -> item.getOrdemServico().getId()));
        Map<Long, List<ItemPecaOs>> pecasPorOrdem = itemPecaOsRepository.buscarPorOrdens(ids).stream()
                .collect(Collectors.groupingBy(item -> item.getOrdemServico().getId()));

        return ordens.stream()
                .map(ordem -> OrdemServicoResponse.fromEntity(
                        ordem,
                        itensPorOrdem.getOrDefault(ordem.getId(), List.of()),
                        pecasPorOrdem.getOrDefault(ordem.getId(), List.of())))
                .toList();
    }

    private OrdemServicoResponse resposta(OrdemServico ordem, List<ItemServicoOs> itensServico) {
        List<ItemPecaOs> itensPeca = itemPecaOsRepository.buscarPorOrdens(List.of(ordem.getId()));
        return OrdemServicoResponse.fromEntity(ordem, itensServico, itensPeca);
    }

    private OrdemServico buscarOrdemParaAlteracao(Long id) {
        return ordemServicoRepository.findOneById(id)
                .orElseThrow(() -> new OrdemServicoNaoEncontradaException(id));
    }

    private void validarTitularidade(OrdemServico ordem, Long clienteId) {
        if (clienteId == null || !ordem.getCliente().getId().equals(clienteId)) {
            throw new ClienteNaoAutorizadoException();
        }
    }

    private List<Servico> buscarServicos(List<Long> ids) {
        if (ids.isEmpty() || new HashSet<>(ids).size() != ids.size()) {
            throw new AberturaOrdemInvalidaException("Informe pelo menos um serviço e evite IDs repetidos.");
        }

        Map<Long, Servico> servicosPorId = servicoRepository.findAllById(ids).stream()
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
