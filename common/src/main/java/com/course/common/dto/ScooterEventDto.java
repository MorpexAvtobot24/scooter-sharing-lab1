package com.course.common.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.UUID;

public record ScooterEventDto(
        @NotNull UUID eventId,
        @NotNull UUID scooterId,
        @NotBlank String eventType,
        @NotBlank String message,
        @NotNull Instant occurredAt
) {
}
