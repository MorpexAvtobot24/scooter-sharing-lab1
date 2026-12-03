package com.course.app.scooter;

import java.math.BigDecimal;
import java.time.Instant;

public record ScooterHistoryEntry(
        int revision,
        String changeType,
        Instant changedAt,
        String author,
        ScooterState state
) {
    public record ScooterState(
            Long id,
            String serialNumber,
            String model,
            Integer batteryLevel,
            BigDecimal pricePerMinute,
            ScooterStatus status,
            Instant createdAt,
            String createdBy,
            Instant updatedAt,
            String updatedBy
    ) {
    }
}
