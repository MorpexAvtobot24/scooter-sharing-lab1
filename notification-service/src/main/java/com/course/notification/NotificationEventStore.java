package com.course.notification;

import com.course.common.dto.ScooterEventDto;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class NotificationEventStore {

    private final Set<UUID> processedEventIds = new HashSet<>();
    private final List<ScooterEventDto> receivedEvents = new ArrayList<>();

    public synchronized void accept(ScooterEventDto event) {
        if (processedEventIds.add(event.eventId())) {
            receivedEvents.add(event);
        }
    }

    public synchronized List<ScooterEventDto> listEvents() {
        return List.copyOf(receivedEvents);
    }
}
