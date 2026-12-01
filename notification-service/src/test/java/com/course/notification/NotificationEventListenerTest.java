package com.course.notification;

import com.course.common.dto.ScooterEventDto;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NotificationEventListenerTest {

    @Test
    void duplicateEventIdIsStoredOnlyOnce() {
        NotificationEventStore eventStore = new NotificationEventStore();
        NotificationEventListener listener = new NotificationEventListener(eventStore);
        ScooterEventDto event = new ScooterEventDto(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "SCOOTER_CREATED",
                "Scooter created",
                Instant.now());

        listener.receive(event);
        listener.receive(event);

        assertEquals(1, eventStore.listEvents().size());
        assertEquals(event, eventStore.listEvents().get(0));
    }
}
