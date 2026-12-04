package com.example.autoserviceapi.controller.handler;

import com.example.autoserviceapi.controller.OrdemServicoController;
import com.example.autoserviceapi.exception.AberturaOrdemInvalidaException;
import com.example.autoserviceapi.exception.ClienteNaoEncontradoException;
import com.example.autoserviceapi.exception.DocumentoInvalidoException;
import com.example.autoserviceapi.exception.OrdemServicoNaoEncontradaException;
import com.example.autoserviceapi.exception.ServicoNaoEncontradoException;
import com.example.autoserviceapi.exception.VeiculoNaoEncontradoException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = OrdemServicoController.class)
public class OrdemServicoExceptionHandler {

    @ExceptionHandler({DocumentoInvalidoException.class, AberturaOrdemInvalidaException.class})
    public ProblemDetail aberturaInvalida(RuntimeException erro) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, erro.getMessage());
    }

    @ExceptionHandler({
            ClienteNaoEncontradoException.class,
            VeiculoNaoEncontradoException.class,
            ServicoNaoEncontradoException.class,
            OrdemServicoNaoEncontradaException.class
    })
    public ProblemDetail recursoNaoEncontrado(RuntimeException erro) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, erro.getMessage());
    }
}
