package com.example.autoserviceapi.controller.handler;

import com.example.autoserviceapi.controller.VeiculoController;
import com.example.autoserviceapi.exception.ClienteNaoEncontradoException;
import com.example.autoserviceapi.exception.PlacaDuplicadaException;
import com.example.autoserviceapi.exception.PlacaInvalidaException;
import com.example.autoserviceapi.exception.VeiculoNaoEncontradoException;
import com.example.autoserviceapi.exception.VeiculoVinculadoAOrdemException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = VeiculoController.class)
public class VeiculoExceptionHandler {

    @ExceptionHandler(PlacaInvalidaException.class)
    public ProblemDetail placaInvalida(PlacaInvalidaException erro) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, erro.getMessage());
    }

    @ExceptionHandler({ClienteNaoEncontradoException.class, VeiculoNaoEncontradoException.class})
    public ProblemDetail recursoNaoEncontrado(RuntimeException erro) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, erro.getMessage());
    }

    @ExceptionHandler({PlacaDuplicadaException.class, VeiculoVinculadoAOrdemException.class})
    public ProblemDetail conflito(RuntimeException erro) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, erro.getMessage());
    }
}
