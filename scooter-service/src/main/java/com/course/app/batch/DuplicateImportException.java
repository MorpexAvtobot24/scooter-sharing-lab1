package com.course.app.batch;

public class DuplicateImportException extends RuntimeException {

    public DuplicateImportException(String fileName) {
        super("File has already been imported successfully: " + fileName);
    }
}
