package com.course.notification;

import com.course.common.dto.EventDeliveryReceiptDto;
import com.course.common.dto.RiderNotificationStatusDto;
import com.course.common.dto.ScooterAlertSummaryDto;
import com.course.common.dto.ScooterEventDto;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class NotificationEventStore {

    private final Set<UUID> processedEventIds = new HashSet<>();
    private final List<ScooterEventDto> receivedEvents = new ArrayList<>();
    private final Map<UUID, RiderNotificationStatusDto> riderStatuses = new ConcurrentHashMap<>();
    private final Map<UUID, EventDeliveryReceiptDto> deliveryReceipts = new ConcurrentHashMap<>();

    public synchronized void accept(ScooterEventDto event) {
        if (processedEventIds.add(event.eventId())) {
            receivedEvents.add(event);
            deliveryReceipts.put(event.eventId(), new EventDeliveryReceiptDto(
                    event.eventId(), "DELIVERED", Instant.now(), event.message()));
        }
    }

    public synchronized List<ScooterEventDto> listEvents() {
        return List.copyOf(receivedEvents);
    }

    public synchronized Optional<ScooterAlertSummaryDto> findScooterAlertSummary(UUID scooterId) {
        List<ScooterEventDto> scooterEvents = receivedEvents.stream()
                .filter(event -> event.scooterId().equals(scooterId))
                .toList();
        if (scooterEvents.isEmpty()) {
            return Optional.empty();
        }
        String latestStatus = scooterEvents.get(scooterEvents.size() - 1).eventType();
        return Optional.of(new ScooterAlertSummaryDto(scooterId, scooterEvents.size(), latestStatus));
    }

    public Optional<RiderNotificationStatusDto> findRiderNotificationStatus(UUID riderId) {
        return Optional.ofNullable(riderStatuses.get(riderId));
    }

    public void putRiderNotificationStatus(RiderNotificationStatusDto status) {
        riderStatuses.put(status.riderId(), status);
    }

    public Optional<EventDeliveryReceiptDto> findDeliveryReceipt(UUID eventId) {
        return Optional.ofNullable(deliveryReceipts.get(eventId));
    }
}
