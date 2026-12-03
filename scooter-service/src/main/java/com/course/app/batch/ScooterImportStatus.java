package com.course.app.batch;

public record ScooterImportStatus(
        long executionId,
        String status,
        long readCount,
        long writeCount,
        long filterCount,
        long skipCount
) {
}
