package com.example.autoserviceapi.controller;

import com.example.autoserviceapi.dto.cliente.ClienteResponse;
import com.example.autoserviceapi.dto.cliente.CriarClienteRequest;
import com.example.autoserviceapi.service.ClienteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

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
}
