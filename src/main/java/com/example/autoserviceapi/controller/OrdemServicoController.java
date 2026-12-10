package com.example.autoserviceapi.controller;

import com.example.autoserviceapi.dto.ordemservico.AbrirOrdemServicoRequest;
import com.example.autoserviceapi.dto.ordemservico.AdicionarPecaOrdemServicoRequest;
import com.example.autoserviceapi.dto.ordemservico.OrdemServicoResponse;
import com.example.autoserviceapi.dto.ordemservico.FinalizarExecucaoRequest;
import com.example.autoserviceapi.service.OrdemServicoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/ordens-servico")
@Tag(name = "Ordens de serviço")
@SecurityRequirement(name = "bearerAuth")
public class OrdemServicoController {

    private final OrdemServicoService ordemServicoService;

    public OrdemServicoController(OrdemServicoService ordemServicoService) {
        this.ordemServicoService = ordemServicoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrdemServicoResponse abrir(@Valid @RequestBody AbrirOrdemServicoRequest request) {
        return ordemServicoService.abrir(request);
    }

    @PostMapping("/{id}/diagnostico")
    public OrdemServicoResponse iniciarDiagnostico(@PathVariable Long id) {
        return ordemServicoService.iniciarDiagnostico(id);
    }

    @PostMapping("/{id}/diagnostico/concluir")
    public OrdemServicoResponse concluirDiagnostico(@PathVariable Long id) {
        return ordemServicoService.concluirDiagnostico(id);
    }

    @PostMapping("/{id}/orcamento/aprovar")
    public OrdemServicoResponse aprovarOrcamento(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return ordemServicoService.aprovarOrcamento(id, clienteId(jwt));
    }

    @PostMapping("/{id}/orcamento/rejeitar")
    public OrdemServicoResponse rejeitarOrcamento(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return ordemServicoService.rejeitarOrcamento(id, clienteId(jwt));
    }

    @PostMapping("/{id}/finalizar")
    @Operation(summary = "Finalizar a execução da OS",
            description = "Informe uma duração, em minutos, para cada item de serviço da ordem. Essa informação alimenta o relatório de tempos médios.")
    public OrdemServicoResponse finalizarExecucao(
            @PathVariable Long id,
            @Valid @RequestBody FinalizarExecucaoRequest request
    ) {
        return ordemServicoService.finalizarExecucao(id, request);
    }

    @PostMapping("/{id}/entregar")
    public OrdemServicoResponse registrarEntrega(@PathVariable Long id) {
        return ordemServicoService.registrarEntrega(id);
    }

    @PostMapping("/{id}/pecas-insumos")
    public OrdemServicoResponse adicionarPeca(
            @PathVariable Long id,
            @Valid @RequestBody AdicionarPecaOrdemServicoRequest request
    ) {
        return ordemServicoService.adicionarPeca(id, request);
    }

    @GetMapping
    public List<OrdemServicoResponse> listar(@AuthenticationPrincipal Jwt jwt) {
        return ordemServicoService.listar(clienteId(jwt));
    }

    @GetMapping("/{id}")
    public OrdemServicoResponse buscarPorId(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return ordemServicoService.buscarPorId(id, clienteId(jwt));
    }

    private Long clienteId(Jwt jwt) {
        if (jwt == null) return null;
        Object value = jwt.getClaims().get("clienteId");
        return value instanceof Number number ? number.longValue() : null;
    }
}
