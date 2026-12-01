package com.example.autoserviceapi.controller;

import com.example.autoserviceapi.exception.DocumentoDuplicadoException;
import com.example.autoserviceapi.exception.DocumentoInvalidoException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = ClienteController.class)
public class ClienteExceptionHandler {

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