package com.example.autoserviceapi.application.port.out.cliente;

import com.example.autoserviceapi.domain.Cliente;

import java.util.List;

public interface ListarClientesAtivosPort {

    List<Cliente> listarClientesAtivosPorIdCrescente();
}
