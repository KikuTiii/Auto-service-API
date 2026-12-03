package com.example.autoserviceapi.controller;

import com.example.autoserviceapi.dto.ordemservico.AbrirOrdemServicoRequest;
import com.example.autoserviceapi.dto.ordemservico.OrdemServicoResponse;
import com.example.autoserviceapi.service.OrdemServicoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ordens-servico")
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
}
