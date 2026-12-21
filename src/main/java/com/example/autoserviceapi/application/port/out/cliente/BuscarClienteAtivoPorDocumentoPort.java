package com.example.autoserviceapi.application.port.out.cliente;

import com.example.autoserviceapi.domain.Cliente;
import com.example.autoserviceapi.domain.enums.TipoDocumento;

import java.util.Optional;

public interface BuscarClienteAtivoPorDocumentoPort {

    Optional<Cliente> buscarAtivoPorDocumento(TipoDocumento tipoDocumento, String documento);
}
