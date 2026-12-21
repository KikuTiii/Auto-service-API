package com.example.autoserviceapi.controller;

import com.example.autoserviceapi.application.port.in.cliente.BuscarClientePorIdUseCase;
import com.example.autoserviceapi.application.port.in.cliente.AtualizarClienteCommand;
import com.example.autoserviceapi.application.port.in.cliente.AtualizarClienteUseCase;
import com.example.autoserviceapi.application.port.in.cliente.CadastrarClienteCommand;
import com.example.autoserviceapi.application.port.in.cliente.CadastrarClienteUseCase;
import com.example.autoserviceapi.application.port.in.cliente.ClienteCadastrado;
import com.example.autoserviceapi.application.port.in.cliente.ClienteAtualizado;
import com.example.autoserviceapi.application.port.in.cliente.ClienteEncontrado;
import com.example.autoserviceapi.application.port.in.cliente.ClienteResumo;
import com.example.autoserviceapi.application.port.in.cliente.DesativarClienteUseCase;
import com.example.autoserviceapi.application.port.in.cliente.ListarClientesUseCase;
import com.example.autoserviceapi.dto.cliente.AtualizarClienteRequest;
import com.example.autoserviceapi.dto.cliente.ClienteResponse;
import com.example.autoserviceapi.dto.cliente.CriarClienteRequest;
import com.example.autoserviceapi.service.ClienteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/clientes")
@Tag(name = "Clientes")
@SecurityRequirement(name = "bearerAuth")
public class ClienteController {

    private final ClienteService clienteService;
    private final CadastrarClienteUseCase cadastrarClienteUseCase;
    private final BuscarClientePorIdUseCase buscarClientePorIdUseCase;
    private final ListarClientesUseCase listarClientesUseCase;
    private final AtualizarClienteUseCase atualizarClienteUseCase;
    private final DesativarClienteUseCase desativarClienteUseCase;

    public ClienteController(
            ClienteService clienteService,
            CadastrarClienteUseCase cadastrarClienteUseCase,
            BuscarClientePorIdUseCase buscarClientePorIdUseCase,
            ListarClientesUseCase listarClientesUseCase,
            AtualizarClienteUseCase atualizarClienteUseCase,
            DesativarClienteUseCase desativarClienteUseCase
    ) {
        this.clienteService = clienteService;
        this.cadastrarClienteUseCase = cadastrarClienteUseCase;
        this.buscarClientePorIdUseCase = buscarClientePorIdUseCase;
        this.listarClientesUseCase = listarClientesUseCase;
        this.atualizarClienteUseCase = atualizarClienteUseCase;
        this.desativarClienteUseCase = desativarClienteUseCase;
    }

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public ClienteResponse cadastrar(@Valid @RequestBody CriarClienteRequest request) {
        CadastrarClienteCommand command = new CadastrarClienteCommand(
                request.nome(),
                request.tipoDocumento(),
                request.documento()
        );

        ClienteCadastrado cliente = cadastrarClienteUseCase.cadastrar(command);
        return new ClienteResponse(cliente.clienteId(), cliente.nome(), cliente.tipoDocumento());
    }

    @GetMapping("/{id}")
    public ClienteResponse buscarPorId(@PathVariable Long id) {
        ClienteEncontrado cliente = buscarClientePorIdUseCase.buscarClientePorId(id);
        return new ClienteResponse(cliente.clienteId(), cliente.nome(), cliente.tipoDocumento());
    }

    @GetMapping
    public List<ClienteResponse> listar() {
        return listarClientesUseCase.listarClientes().stream()
                .map(cliente -> new ClienteResponse(
                        cliente.clienteId(),
                        cliente.nome(),
                        cliente.tipoDocumento()
                ))
                .toList();
    }

    @PatchMapping("/{id}")
    public ClienteResponse atualizar(@PathVariable Long id, @Valid @RequestBody AtualizarClienteRequest request) {
        AtualizarClienteCommand command = new AtualizarClienteCommand(id, request.nome());
        ClienteAtualizado cliente = atualizarClienteUseCase.atualizar(command);
        return new ClienteResponse(cliente.clienteId(), cliente.nome(), cliente.tipoDocumento());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desativar(@PathVariable Long id) {
        desativarClienteUseCase.desativar(id);
    }
}
