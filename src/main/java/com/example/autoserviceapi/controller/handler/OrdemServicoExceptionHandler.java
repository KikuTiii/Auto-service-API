package com.example.autoserviceapi.controller.handler;

import com.example.autoserviceapi.controller.OrdemServicoController;
import com.example.autoserviceapi.exception.*;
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
            PecaInsumoNaoEncontradoException.class,
            OrdemServicoNaoEncontradaException.class
    })
    public ProblemDetail recursoNaoEncontrado(RuntimeException erro) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, erro.getMessage());
    }

    @ExceptionHandler(TransicaoOrdemServicoInvalidaException.class)
    public ProblemDetail transicaoInvalida(TransicaoOrdemServicoInvalidaException erro) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, erro.getMessage());
    }

    @ExceptionHandler(ClienteNaoAutorizadoException.class)
    public ProblemDetail clienteNaoAutorizado(ClienteNaoAutorizadoException erro) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, erro.getMessage());
    }

    @ExceptionHandler(MovimentacaoEstoqueException.class)
    public ProblemDetail estoqueInsuficiente(MovimentacaoEstoqueException erro) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, erro.getMessage());
    }
}
