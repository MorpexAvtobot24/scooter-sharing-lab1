package com.course.app.scooter;

import com.course.common.dto.ScooterEventDto;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.UUID;

@Component
public class ScooterEventFactory {

    public ScooterEventDto create(Long scooterId, String eventType, String message) {
        // Keep the event identity stable while the scooter API still uses numeric IDs.
        UUID stableScooterId = UUID.nameUUIDFromBytes(
                ("scooter:" + scooterId).getBytes(StandardCharsets.UTF_8));
        return new ScooterEventDto(UUID.randomUUID(), stableScooterId, eventType, message, Instant.now());
    }
}
