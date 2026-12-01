package com.example.autoserviceapi.controller;

import com.example.autoserviceapi.dto.cliente.AtualizarClienteRequest;
import com.example.autoserviceapi.dto.cliente.ClienteResponse;
import com.example.autoserviceapi.dto.cliente.CriarClienteRequest;
import com.example.autoserviceapi.service.ClienteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public ClienteResponse cadastrar(@Valid @RequestBody CriarClienteRequest request){
        return clienteService.cadastrar(request);
    }

    @GetMapping("/{id}")
    public ClienteResponse buscarPorId(@PathVariable Long id) {
        return clienteService.buscarPorId(id);
    }

    @GetMapping
    public List<ClienteResponse> listar() {
        return clienteService.listar();
    }

    @PatchMapping("/{id}")
    public ClienteResponse atualizar(@PathVariable Long id, @Valid @RequestBody AtualizarClienteRequest request) {
        return clienteService.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desativar(@PathVariable Long id) {
        clienteService.desativar(id);
    }
}
