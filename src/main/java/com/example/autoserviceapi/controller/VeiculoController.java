package com.example.autoserviceapi.controller;

import com.example.autoserviceapi.application.port.in.veiculo.BuscarVeiculoPorIdUseCase;
import com.example.autoserviceapi.application.port.in.veiculo.AtualizarVeiculoCommand;
import com.example.autoserviceapi.application.port.in.veiculo.AtualizarVeiculoUseCase;
import com.example.autoserviceapi.application.port.in.veiculo.CadastrarVeiculoCommand;
import com.example.autoserviceapi.application.port.in.veiculo.CadastrarVeiculoUseCase;
import com.example.autoserviceapi.application.port.in.veiculo.DeletarVeiculoUseCase;
import com.example.autoserviceapi.application.port.in.veiculo.ListarVeiculosUseCase;
import com.example.autoserviceapi.dto.veiculo.AtualizarVeiculoRequest;
import com.example.autoserviceapi.dto.veiculo.CriarVeiculoRequest;
import com.example.autoserviceapi.dto.veiculo.VeiculoResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@Transactional
@RequestMapping("/veiculos")
@Tag(name = "Veículos")
@SecurityRequirement(name = "bearerAuth")
public class VeiculoController {

    private final CadastrarVeiculoUseCase cadastrarVeiculoUseCase;
    private final BuscarVeiculoPorIdUseCase buscarVeiculoPorIdUseCase;
    private final ListarVeiculosUseCase listarVeiculosUseCase;
    private final AtualizarVeiculoUseCase atualizarVeiculoUseCase;
    private final DeletarVeiculoUseCase deletarVeiculoUseCase;

    public VeiculoController(
            CadastrarVeiculoUseCase cadastrarVeiculoUseCase,
            BuscarVeiculoPorIdUseCase buscarVeiculoPorIdUseCase,
            ListarVeiculosUseCase listarVeiculosUseCase,
            AtualizarVeiculoUseCase atualizarVeiculoUseCase,
            DeletarVeiculoUseCase deletarVeiculoUseCase
    ) {
        this.cadastrarVeiculoUseCase = cadastrarVeiculoUseCase;
        this.buscarVeiculoPorIdUseCase = buscarVeiculoPorIdUseCase;
        this.listarVeiculosUseCase = listarVeiculosUseCase;
        this.atualizarVeiculoUseCase = atualizarVeiculoUseCase;
        this.deletarVeiculoUseCase = deletarVeiculoUseCase;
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

    @Transactional(readOnly = true)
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

    @Transactional(readOnly = true)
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
        var atualizado = atualizarVeiculoUseCase.atualizar(new AtualizarVeiculoCommand(
                id,
                request.placa(),
                request.marca(),
                request.modelo(),
                request.ano()
        ));
        return new VeiculoResponse(
                atualizado.veiculoId(),
                atualizado.clienteId(),
                atualizado.placa(),
                atualizado.marca(),
                atualizado.modelo(),
                atualizado.ano()
        );
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletar(@PathVariable Long id) {
        deletarVeiculoUseCase.deletar(id);
    }
}
