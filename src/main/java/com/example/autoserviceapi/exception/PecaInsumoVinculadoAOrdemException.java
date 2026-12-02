package com.example.autoserviceapi.exception;

public class PecaInsumoVinculadoAOrdemException extends RuntimeException {
    public PecaInsumoVinculadoAOrdemException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
