package com.example.tp_m2_web.config;

import java.util.ArrayList;
import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.example.tp_m2_web.dto.ApiErrorDTO;
import com.example.tp_m2_web.exception.UserAlreadyExistsException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiErrorDTO> handleConflict(DataIntegrityViolationException ex) {
        String lowerMessage = ex.getMostSpecificCause().getMessage().toLowerCase();
        List<String> errors = new ArrayList<>();

        if (lowerMessage.contains("username")) {
            errors.add("Username already exists");
        }
        if (lowerMessage.contains("email")) {
            errors.add("Email already exists");
        }
        if (errors.isEmpty()) {
            errors.add("Unique constraint violation");
        }

        ApiErrorDTO apiError = new ApiErrorDTO(HttpStatus.CONFLICT.value(), "Data integrity violation", errors, System.currentTimeMillis());
        return new ResponseEntity<>(apiError, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorDTO> handleValidation(MethodArgumentNotValidException ex) {
        List<String> errors = ex.getBindingResult()
                                .getFieldErrors()
                                .stream()
                                .map(f -> f.getField() + ": " + f.getDefaultMessage())
                                .toList();
        ApiErrorDTO apiError = new ApiErrorDTO(HttpStatus.BAD_REQUEST.value(), "Validation failed", errors, System.currentTimeMillis());
        return new ResponseEntity<>(apiError, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(UserAlreadyExistsException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public void handleUserAlreadyExists() {}
}
