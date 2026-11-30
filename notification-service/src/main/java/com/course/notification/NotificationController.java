package com.course.notification;

import com.course.common.dto.ScooterEventDto;
import jakarta.validation.Valid;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final List<ScooterEventDto> receivedEvents = new CopyOnWriteArrayList<>();

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ScooterEventDto acceptEvent(@Valid @RequestBody ScooterEventDto event) {
        ScooterEventDto normalized = new ScooterEventDto(
                event.scooterId(),
                event.eventType(),
                event.message(),
                event.occurredAt() != null ? event.occurredAt() : Instant.now()
        );
        receivedEvents.add(normalized);
        return normalized;
    }

    @GetMapping
    public List<ScooterEventDto> listEvents() {
        return List.copyOf(receivedEvents);
    }
}
