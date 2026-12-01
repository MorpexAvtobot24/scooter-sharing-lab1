package com.course.app.integration.exception;

public class RemoteResourceNotFoundException extends RuntimeException {
    public RemoteResourceNotFoundException(String message) {
        super(message);
    }

    public RemoteResourceNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
