package com.course.app.integration.exception;

public class CircuitBreakerOpenException extends RuntimeException {
    public CircuitBreakerOpenException(String message, Throwable cause) {
        super(message, cause);
    }
}
