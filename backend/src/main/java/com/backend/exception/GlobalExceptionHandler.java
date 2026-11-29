package com.backend.exception;

import java.time.Instant;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice 
public class GlobalExceptionHandler {

    @ExceptionHandler(ErroreApiEsterna.class)
    public ResponseEntity<Map<String, Object>> erroreApiEsterna(ErroreApiEsterna ex) {
        Map<String, Object> body = Map.of(
            "timestamp", Instant.now().toString(),
            "status", HttpStatus.BAD_GATEWAY.value(),
            "error", HttpStatus.BAD_GATEWAY.getReasonPhrase(),
            "message", ex.getMessage()
        );
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(body);
    } 

}
