package com.course.app.reporting;

public record GeneratedPdfDocument(
        String documentKey,
        String fileName,
        String contentType,
        byte[] pdfContent
) {
}
