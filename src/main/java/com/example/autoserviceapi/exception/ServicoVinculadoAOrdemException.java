package com.example.autoserviceapi.exception;

public class ServicoVinculadoAOrdemException extends RuntimeException {
    public ServicoVinculadoAOrdemException(Long id, Throwable causa) {
        super("O serviço " + id + " possui ordens de serviço vinculadas.", causa);
    }
}
