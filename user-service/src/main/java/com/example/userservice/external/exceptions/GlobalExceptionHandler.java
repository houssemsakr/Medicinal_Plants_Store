package com.example.userservice.external.exceptions;

import com.example.userservice.external.exceptions.custom.IDNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    public record ApiError(String message, String error, HttpStatus status, int statusCode) {
    }

    @ExceptionHandler(IDNotFoundException.class)
    public ResponseEntity<ApiError> handleIDNotFoundException(IDNotFoundException ex) {
        HttpStatus status = HttpStatus.NOT_FOUND;
        return new ResponseEntity<>(
                new ApiError("Resource Not Found!!",
                        ex.getLocalizedMessage(),
                        status,
                        status.value()),
                status);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiError> handleResponseStatusException(ResponseStatusException ex) {
        HttpStatus status = HttpStatus.valueOf(ex.getStatusCode().value());
        return new ResponseEntity<>(
                new ApiError(ex.getReason(),
                        ex.getMessage(),
                        status,
                        status.value()),
                status);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleGenericException(Exception ex) {
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        return new ResponseEntity<>(
                new ApiError("Internal Server Error",
                        ex.getMessage(),
                        status,
                        status.value()),
                status);
    }
}