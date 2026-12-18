package com.example.autoserviceapi.application.port.in.cliente;

import com.example.autoserviceapi.domain.enums.TipoDocumento;

public record ClienteEncontrado(
        Long clienteId,
        String nome,
        TipoDocumento tipoDocumento
) {
}
