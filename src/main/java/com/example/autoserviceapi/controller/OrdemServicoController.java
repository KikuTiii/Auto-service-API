package com.example.autoserviceapi.controller;

import com.example.autoserviceapi.application.port.in.ordemservico.AbrirOrdemServicoCommand;
import com.example.autoserviceapi.application.port.in.ordemservico.AdicionarPecaOrdemServicoCommand;
import com.example.autoserviceapi.application.port.in.ordemservico.FinalizarExecucaoOrdemServicoCommand;
import com.example.autoserviceapi.application.port.in.ordemservico.OrdemServicoUseCase;
import com.example.autoserviceapi.dto.ordemservico.AbrirOrdemServicoRequest;
import com.example.autoserviceapi.dto.ordemservico.AdicionarPecaOrdemServicoRequest;
import com.example.autoserviceapi.dto.ordemservico.OrdemServicoResponse;
import com.example.autoserviceapi.dto.ordemservico.FinalizarExecucaoRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;

@RestController
@Transactional
@RequestMapping("/ordens-servico")
@Tag(name = "Ordens de serviço")
@SecurityRequirement(name = "bearerAuth")
public class OrdemServicoController {

    private final OrdemServicoUseCase ordemServicoUseCase;

    public OrdemServicoController(OrdemServicoUseCase ordemServicoUseCase) {
        this.ordemServicoUseCase = ordemServicoUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrdemServicoResponse abrir(@Valid @RequestBody AbrirOrdemServicoRequest request) {
        return OrdemServicoResponse.fromResultado(ordemServicoUseCase.abrir(new AbrirOrdemServicoCommand(
                request.tipoDocumento(),
                request.documento(),
                request.veiculoId(),
                request.servicoIds())));
    }

    @PostMapping("/{id}/diagnostico")
    public OrdemServicoResponse iniciarDiagnostico(@PathVariable Long id) {
        return OrdemServicoResponse.fromResultado(ordemServicoUseCase.iniciarDiagnostico(id));
    }

    @PostMapping("/{id}/diagnostico/concluir")
    public OrdemServicoResponse concluirDiagnostico(@PathVariable Long id) {
        return OrdemServicoResponse.fromResultado(ordemServicoUseCase.concluirDiagnostico(id));
    }

    @PostMapping("/{id}/orcamento/aprovar")
    public OrdemServicoResponse aprovarOrcamento(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return OrdemServicoResponse.fromResultado(ordemServicoUseCase.aprovarOrcamento(id, clienteId(jwt)));
    }

    @PostMapping("/{id}/orcamento/rejeitar")
    public OrdemServicoResponse rejeitarOrcamento(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return OrdemServicoResponse.fromResultado(ordemServicoUseCase.rejeitarOrcamento(id, clienteId(jwt)));
    }

    @PostMapping("/{id}/finalizar")
    @Operation(summary = "Finalizar a execução da OS",
            description = "Informe uma duração, em minutos, para cada item de serviço da ordem. Essa informação alimenta o relatório de tempos médios.")
    public OrdemServicoResponse finalizarExecucao(
            @PathVariable Long id,
            @Valid @RequestBody FinalizarExecucaoRequest request
    ) {
        return OrdemServicoResponse.fromResultado(ordemServicoUseCase.finalizarExecucao(
                new FinalizarExecucaoOrdemServicoCommand(
                        id,
                        request.servicos().stream()
                                .map(item -> new FinalizarExecucaoOrdemServicoCommand.DuracaoServico(
                                        item.itemServicoId(),
                                        item.duracaoMinutos()))
                                .toList())));
    }

    @PostMapping("/{id}/entregar")
    public OrdemServicoResponse registrarEntrega(@PathVariable Long id) {
        return OrdemServicoResponse.fromResultado(ordemServicoUseCase.registrarEntrega(id));
    }

    @PostMapping("/{id}/pecas-insumos")
    public OrdemServicoResponse adicionarPeca(
            @PathVariable Long id,
            @Valid @RequestBody AdicionarPecaOrdemServicoRequest request
    ) {
        return OrdemServicoResponse.fromResultado(ordemServicoUseCase.adicionarPeca(
                new AdicionarPecaOrdemServicoCommand(id, request.pecaInsumoId(), request.quantidade())));
    }

    @Transactional(readOnly = true)
    @GetMapping
    public List<OrdemServicoResponse> listar(@AuthenticationPrincipal Jwt jwt) {
        return ordemServicoUseCase.listar(clienteId(jwt)).stream()
                .map(OrdemServicoResponse::fromResultado)
                .toList();
    }

    @Transactional(readOnly = true)
    @GetMapping("/{id}")
    public OrdemServicoResponse buscarPorId(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return OrdemServicoResponse.fromResultado(ordemServicoUseCase.buscarPorId(id, clienteId(jwt)));
    }

    private Long clienteId(Jwt jwt) {
        if (jwt == null) return null;
        Object value = jwt.getClaims().get("clienteId");
        return value instanceof Number number ? number.longValue() : null;
    }
}
