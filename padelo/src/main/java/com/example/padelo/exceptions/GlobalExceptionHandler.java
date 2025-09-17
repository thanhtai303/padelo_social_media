package com.example.padelo.exceptions;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import com.example.padelo.dtos.ResponseObject;

@ControllerAdvice
public class GlobalExceptionHandler {
  @ExceptionHandler(RuntimeException.class)
  ResponseEntity<ResponseObject> handleRuntimeException(RuntimeException e) {
    return ResponseEntity.badRequest()
        .body(new ResponseObject("error", "400", e.getMessage(), null, null));
  }
}
