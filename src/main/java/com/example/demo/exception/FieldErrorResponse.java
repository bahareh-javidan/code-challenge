package com.example.demo.exception;

public record FieldErrorResponse(
        String field,
        String message,
        String code
) {
}
