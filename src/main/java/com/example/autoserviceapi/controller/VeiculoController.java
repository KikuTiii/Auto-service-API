package com.example.autoserviceapi.controller;

import com.example.autoserviceapi.dto.veiculo.AtualizarVeiculoRequest;
import com.example.autoserviceapi.dto.veiculo.CriarVeiculoRequest;
import com.example.autoserviceapi.dto.veiculo.VeiculoResponse;
import com.example.autoserviceapi.service.VeiculoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/veiculos")
@Tag(name = "Veículos")
@SecurityRequirement(name = "bearerAuth")
public class VeiculoController {

    private final VeiculoService veiculoService;

    public VeiculoController(VeiculoService veiculoService) {
        this.veiculoService = veiculoService;
    }

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public VeiculoResponse cadastrar(@Valid @RequestBody CriarVeiculoRequest request){
        return veiculoService.cadastrar(request);
    }

    @GetMapping("/{id}")
    public VeiculoResponse buscarPorId(@PathVariable Long id){
        return veiculoService.buscarPorId(id);
    }

    @GetMapping
    public List<VeiculoResponse> listar() {
        return veiculoService.listar();
    }

    @PutMapping("/{id}")
    public VeiculoResponse atualizar(
            @PathVariable Long id,
            @Valid @RequestBody AtualizarVeiculoRequest request
    ) {
        return veiculoService.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletar(@PathVariable Long id) {
        veiculoService.deletar(id);
    }
}
