package com.practice.reservation.exception;

import com.practice.reservation.dto.response.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // TODO:
    // Add @ExceptionHandler methods for:
    // 1. OutOfStockException -> HTTP 409
    // 2. ResourceNotFoundException / IllegalArgumentException -> HTTP 400 or 404 based on your approach
    // 3. Validation errors -> HTTP 400
    // 4. Generic fallback -> HTTP 500

    @ExceptionHandler(OutOfStockException.class)
    public ResponseEntity<Map<String,String>> handleOutOfStock(OutOfStockException ex){
           Map<String,String> body = new HashMap<>();
           body.put("error",ex.getMessage());

           return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleIllegalArgument(ResourceNotFoundException ex){
        Map<String,String> body = new HashMap<>();
        body.put("error",ex.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

}
