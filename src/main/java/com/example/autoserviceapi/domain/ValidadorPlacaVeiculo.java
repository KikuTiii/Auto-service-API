package com.example.autoserviceapi.domain;

import com.example.autoserviceapi.exception.PlacaInvalidaException;

import java.util.Locale;

public final class ValidadorPlacaVeiculo {

    private ValidadorPlacaVeiculo(){}

    public static String normalizarPlaca(String placa) {
        String valor = placa.strip().toUpperCase(Locale.ROOT);

        boolean formatoAntigo = valor.matches("[A-Z]{3}-?[0-9]{4}");
        boolean formatoMercosul = valor.matches("[A-Z]{3}[0-9][A-Z][0-9]{2}");

        if (!formatoAntigo && !formatoMercosul) {
            throw new PlacaInvalidaException(
                    "Informe uma placa no formato ABC1234, ABC-1234 ou ABC1D23."
            );
        }

        return valor.replace("-", "");
    }
}
