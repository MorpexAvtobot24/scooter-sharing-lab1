package com.course.common.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.Instant;
import java.util.UUID;

public record ScooterEventDto(
        UUID scooterId,
        @NotBlank String eventType,
        @NotBlank String message,
        Instant occurredAt
) {
}
