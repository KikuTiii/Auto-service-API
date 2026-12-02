package com.example.autoserviceapi.controller.handler;

import com.example.autoserviceapi.controller.ServicoController;
import com.example.autoserviceapi.exception.ServicoNaoEncontradoException;
import com.example.autoserviceapi.exception.ServicoVinculadoAOrdemException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = ServicoController.class)
public class ServicoExceptionHandler {

    @ExceptionHandler(ServicoNaoEncontradoException.class)
    public ProblemDetail servicoNaoEncontrado(ServicoNaoEncontradoException erro) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, erro.getMessage());
    }

    @ExceptionHandler(ServicoVinculadoAOrdemException.class)
    public ProblemDetail servicoVinculadoAOrdem(ServicoVinculadoAOrdemException erro) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, erro.getMessage());
    }
}
