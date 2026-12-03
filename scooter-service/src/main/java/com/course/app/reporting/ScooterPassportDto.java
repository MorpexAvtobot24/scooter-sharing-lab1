package com.course.app.reporting;

public record ScooterPassportDto(
        String documentNumber,
        String issuedAt,
        String serialNumber,
        String model,
        Integer batteryLevel,
        String status
) {
}
