package com.course.app.batch;

public class InvalidCsvRowException extends RuntimeException {

    public InvalidCsvRowException(String message) {
        super(message);
    }

    public InvalidCsvRowException(String message, Throwable cause) {
        super(message, cause);
    }
}
