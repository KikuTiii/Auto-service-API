package com.example.autoserviceapi.controller.handler;

import com.example.autoserviceapi.service.AutenticacaoService;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class SecurityExceptionHandler {
    @ExceptionHandler(AutenticacaoService.CredenciaisInvalidasException.class)
    public ResponseEntity<Map<String, String>> credenciaisInvalidas(RuntimeException erro) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("erro", erro.getMessage()));
    }
}
