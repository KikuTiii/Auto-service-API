package com.example.autoserviceapi.application.port.in.cliente;

import com.example.autoserviceapi.domain.enums.TipoDocumento;

public record BuscarClientePorDocumentoCommand(
        TipoDocumento tipoDocumento,
        String documento
) {
}
