package com.pool.gateway.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GatewayExceptionHandler {
    @ExceptionHandler(GatewayException.class)
    ResponseEntity<String> handleGatewayException(GatewayException exception) {
        return ResponseEntity.status(exception.getStatus()).body(exception.getResponseBody());
    }
}
