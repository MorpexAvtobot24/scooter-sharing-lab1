package com.course.notification;

import com.course.common.dto.ScooterEventDto;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationEventStore eventStore;

    public NotificationController(NotificationEventStore eventStore) {
        this.eventStore = eventStore;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ScooterEventDto acceptEvent(@Valid @RequestBody ScooterEventDto event) {
        eventStore.accept(event);
        return event;
    }

    @GetMapping
    public List<ScooterEventDto> listEvents() {
        return eventStore.listEvents();
    }
}
