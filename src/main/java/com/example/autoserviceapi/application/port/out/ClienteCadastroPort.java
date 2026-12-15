package com.example.autoserviceapi.application.port.out;

import com.example.autoserviceapi.domain.Cliente;

public interface ClienteCadastroPort {

    boolean existePorDocumento(String documento);

    Cliente salvarCliente(Cliente cliente);
}
