package com.example.autoserviceapi.controller.handler;

import com.example.autoserviceapi.exception.ClienteAtivoNaoEncontradoException;
import com.example.autoserviceapi.exception.ContaClienteJaExisteException;
import com.example.autoserviceapi.exception.CredenciaisInvalidasException;
import com.example.autoserviceapi.exception.UsernameJaEmUsoException;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class SecurityExceptionHandler {
    @ExceptionHandler(CredenciaisInvalidasException.class)
    public ResponseEntity<Map<String, String>> credenciaisInvalidas(RuntimeException erro) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("erro", erro.getMessage()));
    }

    @ExceptionHandler(ClienteAtivoNaoEncontradoException.class)
    public ProblemDetail clienteAtivoNaoEncontrado(ClienteAtivoNaoEncontradoException erro) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, erro.getMessage());
    }

    @ExceptionHandler({UsernameJaEmUsoException.class, ContaClienteJaExisteException.class})
    public ProblemDetail contaEmConflito(RuntimeException erro) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, erro.getMessage());
    }
}
