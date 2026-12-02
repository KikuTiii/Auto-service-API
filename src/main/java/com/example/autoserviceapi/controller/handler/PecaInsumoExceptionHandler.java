package com.example.autoserviceapi.controller.handler;

import com.example.autoserviceapi.controller.PecaInsumoController;
import com.example.autoserviceapi.exception.MovimentacaoEstoqueException;
import com.example.autoserviceapi.exception.PecaInsumoComEstoqueException;
import com.example.autoserviceapi.exception.PecaInsumoNaoEncontradoException;
import com.example.autoserviceapi.exception.PecaInsumoVinculadoAOrdemException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = PecaInsumoController.class)
public class PecaInsumoExceptionHandler {

    @ExceptionHandler(PecaInsumoNaoEncontradoException.class)
    public ProblemDetail itemNaoEncontrado(PecaInsumoNaoEncontradoException erro) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, erro.getMessage());
    }

    @ExceptionHandler({
            MovimentacaoEstoqueException.class,
            PecaInsumoComEstoqueException.class,
            PecaInsumoVinculadoAOrdemException.class
    })
    public ProblemDetail conflito(RuntimeException erro) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, erro.getMessage());
    }
}
