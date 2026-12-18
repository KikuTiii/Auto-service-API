package com.example.autoserviceapi.application.port.out.cliente;

import com.example.autoserviceapi.domain.Cliente;

public interface ClienteCadastroPort {

    boolean existePorDocumento(String documento);

    Cliente salvarCliente(Cliente cliente);
}
