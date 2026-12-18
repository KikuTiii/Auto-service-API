package com.example.autoserviceapi.application.port.in.cliente;

import com.example.autoserviceapi.domain.enums.TipoDocumento;

public record CadastrarClienteCommand(
        String nome,
        TipoDocumento tipoDocumento,
        String documento
) {
}
