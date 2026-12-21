package com.example.autoserviceapi.application.port.in.cliente;

import com.example.autoserviceapi.domain.enums.TipoDocumento;

public record ClienteAtualizado(
        Long clienteId,
        String nome,
        TipoDocumento tipoDocumento
) {
}
