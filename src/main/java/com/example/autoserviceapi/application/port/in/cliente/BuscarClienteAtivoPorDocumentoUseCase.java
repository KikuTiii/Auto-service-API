package com.example.autoserviceapi.application.port.in.cliente;

public interface BuscarClienteAtivoPorDocumentoUseCase {

    Long buscarClienteId(BuscarClientePorDocumentoCommand command);
}
