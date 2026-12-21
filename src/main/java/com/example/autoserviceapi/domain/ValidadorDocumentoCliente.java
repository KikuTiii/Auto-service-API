package com.example.autoserviceapi.domain;

import com.example.autoserviceapi.domain.enums.TipoDocumento;
import com.example.autoserviceapi.exception.DocumentoInvalidoException;

import java.util.Locale;

public final class ValidadorDocumentoCliente {

    private ValidadorDocumentoCliente() {
    }

    public static String normalizarEValidar(TipoDocumento tipo, String documento) {
        String valor = documento.strip();
        boolean formatoValido = switch (tipo) {
            case CPF -> valor.matches("[0-9]{11}|[0-9]{3}\\.[0-9]{3}\\.[0-9]{3}-[0-9]{2}");
            case CNPJ -> valor.matches(
                    "[A-Za-z0-9]{12}[0-9]{2}"
                            + "|[A-Za-z0-9]{2}\\.[A-Za-z0-9]{3}\\.[A-Za-z0-9]{3}/[A-Za-z0-9]{4}-[0-9]{2}"
            );
        };

        if (!formatoValido) {
            throw new DocumentoInvalidoException("Formato inválido para " + tipo + ".");
        }

        String normalizado = valor.replace(".", "")
                .replace("/", "")
                .replace("-", "")
                .toUpperCase(Locale.ROOT);

        validarDigitosVerificadores(tipo, normalizado);
        return normalizado;
    }

    private static void validarDigitosVerificadores(TipoDocumento tipo, String documento) {
        boolean todosIguais = documento.chars()
                .allMatch(caractere -> caractere == documento.charAt(0));

        boolean valido = !todosIguais && switch (tipo) {
            case CPF -> calcularDigitoCpf(documento, 9) == documento.charAt(9) - '0'
                    && calcularDigitoCpf(documento, 10) == documento.charAt(10) - '0';
            case CNPJ -> calcularDigitoCnpj(documento, 12) == documento.charAt(12) - '0'
                    && calcularDigitoCnpj(documento, 13) == documento.charAt(13) - '0';
        };

        if (!valido) {
            throw new DocumentoInvalidoException("Dígitos verificadores inválidos para " + tipo + ".");
        }
    }

    private static int calcularDigitoCpf(String documento, int quantidade) {
        int soma = 0;
        for (int i = 0; i < quantidade; i++) {
            int valor = documento.charAt(i) - '0';
            int peso = quantidade + 1 - i;
            soma += valor * peso;
        }
        return digitoModulo11(soma);
    }

    private static int calcularDigitoCnpj(String documento, int quantidade) {
        int soma = 0;
        for (int i = quantidade - 1; i >= 0; i--) {
            int valor = documento.charAt(i) - '0';
            int peso = 2 + (quantidade - 1 - i) % 8;
            soma += valor * peso;
        }
        return digitoModulo11(soma);
    }

    private static int digitoModulo11(int soma) {
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }
}
