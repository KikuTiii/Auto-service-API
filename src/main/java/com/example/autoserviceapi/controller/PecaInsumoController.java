package com.example.autoserviceapi.controller;

import com.example.autoserviceapi.application.port.in.pecainsumo.AtualizarPecaInsumoCommand;
import com.example.autoserviceapi.application.port.in.pecainsumo.AtualizarPecaInsumoUseCase;
import com.example.autoserviceapi.application.port.in.pecainsumo.BuscarPecaInsumoPorIdUseCase;
import com.example.autoserviceapi.application.port.in.pecainsumo.CadastrarPecaInsumoCommand;
import com.example.autoserviceapi.application.port.in.pecainsumo.CadastrarPecaInsumoUseCase;
import com.example.autoserviceapi.application.port.in.pecainsumo.DeletarPecaInsumoUseCase;
import com.example.autoserviceapi.application.port.in.pecainsumo.ListarPecasInsumosUseCase;
import com.example.autoserviceapi.application.port.in.pecainsumo.MovimentarEstoqueCommand;
import com.example.autoserviceapi.application.port.in.pecainsumo.PecaInsumoDetalhe;
import com.example.autoserviceapi.application.port.in.pecainsumo.RegistrarEntradaEstoqueUseCase;
import com.example.autoserviceapi.application.port.in.pecainsumo.RegistrarSaidaEstoqueUseCase;
import com.example.autoserviceapi.dto.pecaInsumo.AtualizarPecaInsumoRequest;
import com.example.autoserviceapi.dto.pecaInsumo.CriarPecaInsumoRequest;
import com.example.autoserviceapi.dto.pecaInsumo.MovimentarEstoqueRequest;
import com.example.autoserviceapi.dto.pecaInsumo.PecaInsumoResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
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
@Transactional
@RequestMapping("/pecas-insumos")
@Tag(name = "Peças e insumos")
@SecurityRequirement(name = "bearerAuth")
public class PecaInsumoController {

    private final CadastrarPecaInsumoUseCase cadastrarPecaInsumoUseCase;
    private final ListarPecasInsumosUseCase listarPecasInsumosUseCase;
    private final BuscarPecaInsumoPorIdUseCase buscarPecaInsumoPorIdUseCase;
    private final AtualizarPecaInsumoUseCase atualizarPecaInsumoUseCase;
    private final DeletarPecaInsumoUseCase deletarPecaInsumoUseCase;
    private final RegistrarEntradaEstoqueUseCase registrarEntradaEstoqueUseCase;
    private final RegistrarSaidaEstoqueUseCase registrarSaidaEstoqueUseCase;

    public PecaInsumoController(
            CadastrarPecaInsumoUseCase cadastrarPecaInsumoUseCase,
            ListarPecasInsumosUseCase listarPecasInsumosUseCase,
            BuscarPecaInsumoPorIdUseCase buscarPecaInsumoPorIdUseCase,
            AtualizarPecaInsumoUseCase atualizarPecaInsumoUseCase,
            DeletarPecaInsumoUseCase deletarPecaInsumoUseCase,
            RegistrarEntradaEstoqueUseCase registrarEntradaEstoqueUseCase,
            RegistrarSaidaEstoqueUseCase registrarSaidaEstoqueUseCase
    ) {
        this.cadastrarPecaInsumoUseCase = cadastrarPecaInsumoUseCase;
        this.listarPecasInsumosUseCase = listarPecasInsumosUseCase;
        this.buscarPecaInsumoPorIdUseCase = buscarPecaInsumoPorIdUseCase;
        this.atualizarPecaInsumoUseCase = atualizarPecaInsumoUseCase;
        this.deletarPecaInsumoUseCase = deletarPecaInsumoUseCase;
        this.registrarEntradaEstoqueUseCase = registrarEntradaEstoqueUseCase;
        this.registrarSaidaEstoqueUseCase = registrarSaidaEstoqueUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PecaInsumoResponse cadastrar(@Valid @RequestBody CriarPecaInsumoRequest request) {
        return paraResponse(cadastrarPecaInsumoUseCase.cadastrar(new CadastrarPecaInsumoCommand(
                request.nome(),
                request.tipo(),
                request.precoAtual()
        )));
    }

    @Transactional(readOnly = true)
    @GetMapping
    public List<PecaInsumoResponse> listar() {
        return listarPecasInsumosUseCase.listar().stream()
                .map(this::paraResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    @GetMapping("/{id}")
    public PecaInsumoResponse buscarPorId(@PathVariable Long id) {
        return paraResponse(buscarPecaInsumoPorIdUseCase.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public PecaInsumoResponse atualizar(
            @PathVariable Long id,
            @Valid @RequestBody AtualizarPecaInsumoRequest request
    ) {
        return paraResponse(atualizarPecaInsumoUseCase.atualizar(new AtualizarPecaInsumoCommand(
                id,
                request.nome(),
                request.tipo(),
                request.precoAtual()
        )));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletar(@PathVariable Long id) {
        deletarPecaInsumoUseCase.deletar(id);
    }

    @PostMapping("/{id}/estoque/entradas")
    public PecaInsumoResponse registrarEntrada(
            @PathVariable Long id,
            @Valid @RequestBody MovimentarEstoqueRequest request
    ) {
        return paraResponse(registrarEntradaEstoqueUseCase.registrarEntrada(
                new MovimentarEstoqueCommand(id, request.quantidade())));
    }

    @PostMapping("/{id}/estoque/saidas")
    public PecaInsumoResponse registrarSaida(
            @PathVariable Long id,
            @Valid @RequestBody MovimentarEstoqueRequest request
    ) {
        return paraResponse(registrarSaidaEstoqueUseCase.registrarSaida(
                new MovimentarEstoqueCommand(id, request.quantidade())));
    }

    private PecaInsumoResponse paraResponse(PecaInsumoDetalhe item) {
        return new PecaInsumoResponse(
                item.pecaInsumoId(),
                item.nome(),
                item.tipo(),
                item.precoAtual(),
                item.quantidadeEstoque()
        );
    }
}
