package com.example.esb_service.processors;

public class ValidationException extends RuntimeException {
    public ValidationException(String message) {
        super(message);
    }
}