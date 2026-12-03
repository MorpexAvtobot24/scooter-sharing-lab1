package com.course.app.batch;

public record ScooterCsvRow(
        int lineNumber,
        String serialNumber,
        String model,
        String batteryLevel,
        String pricePerMinute,
        String status
) {
}
