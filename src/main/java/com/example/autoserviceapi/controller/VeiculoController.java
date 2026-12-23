package com.example.autoserviceapi.controller;

import com.example.autoserviceapi.application.port.in.veiculo.BuscarVeiculoPorIdUseCase;
import com.example.autoserviceapi.application.port.in.veiculo.CadastrarVeiculoCommand;
import com.example.autoserviceapi.application.port.in.veiculo.CadastrarVeiculoUseCase;
import com.example.autoserviceapi.application.port.in.veiculo.ListarVeiculosUseCase;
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
    private final CadastrarVeiculoUseCase cadastrarVeiculoUseCase;
    private final BuscarVeiculoPorIdUseCase buscarVeiculoPorIdUseCase;
    private final ListarVeiculosUseCase listarVeiculosUseCase;

    public VeiculoController(
            VeiculoService veiculoService,
            CadastrarVeiculoUseCase cadastrarVeiculoUseCase,
            BuscarVeiculoPorIdUseCase buscarVeiculoPorIdUseCase,
            ListarVeiculosUseCase listarVeiculosUseCase
    ) {
        this.veiculoService = veiculoService;
        this.cadastrarVeiculoUseCase = cadastrarVeiculoUseCase;
        this.buscarVeiculoPorIdUseCase = buscarVeiculoPorIdUseCase;
        this.listarVeiculosUseCase = listarVeiculosUseCase;
    }

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public VeiculoResponse cadastrar(@Valid @RequestBody CriarVeiculoRequest request) {
        var cadastrado = cadastrarVeiculoUseCase.cadastrar(new CadastrarVeiculoCommand(
                request.clienteId(),
                request.placa(),
                request.marca(),
                request.modelo(),
                request.ano()
        ));

        return new VeiculoResponse(
                cadastrado.veiculoId(),
                cadastrado.clienteId(),
                cadastrado.placa(),
                cadastrado.marca(),
                cadastrado.modelo(),
                cadastrado.ano()
        );
    }

    @GetMapping("/{id}")
    public VeiculoResponse buscarPorId(@PathVariable Long id) {
        var encontrado = buscarVeiculoPorIdUseCase.buscarVeiculoPorId(id);
        return new VeiculoResponse(
                encontrado.veiculoId(),
                encontrado.clienteId(),
                encontrado.placa(),
                encontrado.marca(),
                encontrado.modelo(),
                encontrado.ano()
        );
    }

    @GetMapping
    public List<VeiculoResponse> listar() {
        return listarVeiculosUseCase.listarVeiculos().stream()
                .map(veiculo -> new VeiculoResponse(
                        veiculo.veiculoId(),
                        veiculo.clienteId(),
                        veiculo.placa(),
                        veiculo.marca(),
                        veiculo.modelo(),
                        veiculo.ano()
                ))
                .toList();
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
