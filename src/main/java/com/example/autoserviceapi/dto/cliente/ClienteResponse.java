package com.example.autoserviceapi.dto.cliente;

import com.example.autoserviceapi.domain.Cliente;
import com.example.autoserviceapi.domain.enums.TipoDocumento;

public record ClienteResponse(Long clienteId, String nome, TipoDocumento tipoDocumento) {

    public static ClienteResponse fromEntity(Cliente cliente) {
        return new ClienteResponse(
                cliente.getId(),
                cliente.getNome(),
                cliente.getTipoDocumento()
        );
    }
}
