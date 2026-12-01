package com.course.notification;

import com.course.common.dto.EventDeliveryReceiptDto;
import com.course.common.dto.RiderNotificationStatusDto;
import com.course.common.dto.ScooterAlertSummaryDto;
import com.course.common.dto.ScooterEventDto;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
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

    @GetMapping("/scooters/{scooterId}/alerts")
    public ScooterAlertSummaryDto getScooterAlertSummary(@PathVariable UUID scooterId) {
        return eventStore.findScooterAlertSummary(scooterId)
                .orElseThrow(() -> notFound("Alert summary for scooter " + scooterId + " was not found"));
    }

    @GetMapping("/riders/{riderId}/status")
    public RiderNotificationStatusDto getRiderNotificationStatus(@PathVariable UUID riderId) {
        return eventStore.findRiderNotificationStatus(riderId)
                .orElseThrow(() -> notFound("Notification status for rider " + riderId + " was not found"));
    }

    @GetMapping("/events/{eventId}/receipt")
    public EventDeliveryReceiptDto getEventDeliveryReceipt(@PathVariable UUID eventId) {
        return eventStore.findDeliveryReceipt(eventId)
                .orElseThrow(() -> notFound("Delivery receipt for event " + eventId + " was not found"));
    }

    private static ResponseStatusException notFound(String message) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, message);
    }
}
