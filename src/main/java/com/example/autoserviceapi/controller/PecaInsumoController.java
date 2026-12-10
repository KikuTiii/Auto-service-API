package com.example.autoserviceapi.controller;

import com.example.autoserviceapi.dto.pecaInsumo.AtualizarPecaInsumoRequest;
import com.example.autoserviceapi.dto.pecaInsumo.CriarPecaInsumoRequest;
import com.example.autoserviceapi.dto.pecaInsumo.MovimentarEstoqueRequest;
import com.example.autoserviceapi.dto.pecaInsumo.PecaInsumoResponse;
import com.example.autoserviceapi.service.PecaInsumoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/pecas-insumos")
@Tag(name = "Peças e insumos")
@SecurityRequirement(name = "bearerAuth")
public class PecaInsumoController {

    private final PecaInsumoService pecaInsumoService;

    public PecaInsumoController(PecaInsumoService pecaInsumoService) {
        this.pecaInsumoService = pecaInsumoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PecaInsumoResponse cadastrar(@Valid @RequestBody CriarPecaInsumoRequest request) {
        return pecaInsumoService.cadastrar(request);
    }

    @GetMapping
    public List<PecaInsumoResponse> listar() {
        return pecaInsumoService.listar();
    }

    @GetMapping("/{id}")
    public PecaInsumoResponse buscarPorId(@PathVariable Long id) {
        return pecaInsumoService.buscarPorId(id);
    }

    @PutMapping("/{id}")
    public PecaInsumoResponse atualizar(
            @PathVariable Long id,
            @Valid @RequestBody AtualizarPecaInsumoRequest request
    ) {
        return pecaInsumoService.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletar(@PathVariable Long id) {
        pecaInsumoService.deletar(id);
    }

    @PostMapping("/{id}/estoque/entradas")
    public PecaInsumoResponse registrarEntrada(
            @PathVariable Long id,
            @Valid @RequestBody MovimentarEstoqueRequest request
    ) {
        return pecaInsumoService.registrarEntrada(id, request.quantidade());
    }

    @PostMapping("/{id}/estoque/saidas")
    public PecaInsumoResponse registrarSaida(
            @PathVariable Long id,
            @Valid @RequestBody MovimentarEstoqueRequest request
    ) {
        return pecaInsumoService.registrarSaida(id, request.quantidade());
    }
}
