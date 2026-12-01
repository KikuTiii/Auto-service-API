package com.example.autoserviceapi.controller.handler;

import com.example.autoserviceapi.controller.ClienteController;
import com.example.autoserviceapi.exception.ClienteNaoEncontradoException;
import com.example.autoserviceapi.exception.DocumentoDuplicadoException;
import com.example.autoserviceapi.exception.DocumentoInvalidoException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = ClienteController.class)
public class ClienteExceptionHandler {

    @ExceptionHandler(ClienteNaoEncontradoException.class)
    public ProblemDetail clienteNaoEncontrado(ClienteNaoEncontradoException erro) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, erro.getMessage());
    }

    @ExceptionHandler(DocumentoInvalidoException.class)
    public ProblemDetail documentoInvalido(DocumentoInvalidoException erro) {
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, erro.getMessage());
    }

    @ExceptionHandler(DocumentoDuplicadoException.class)
    public ProblemDetail documentoDuplicado(DocumentoDuplicadoException erro) {
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT, erro.getMessage());
    }
}
