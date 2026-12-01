package com.course.app.integration.web;

import com.course.app.integration.service.NotificationQueryService;
import com.course.common.dto.EventDeliveryReceiptDto;
import com.course.common.dto.RiderNotificationStatusDto;
import com.course.common.dto.ScooterAlertSummaryDto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/notification-queries")
public class NotificationQueryController {

    private final NotificationQueryService queryService;

    public NotificationQueryController(NotificationQueryService queryService) {
        this.queryService = queryService;
    }

    @GetMapping("/scooters/{scooterId}/alerts")
    public ScooterAlertSummaryDto getScooterAlertSummary(@PathVariable UUID scooterId) {
        return queryService.getScooterAlertSummary(scooterId);
    }

    @GetMapping("/riders/{riderId}/status")
    public RiderNotificationStatusDto getRiderNotificationStatus(@PathVariable UUID riderId) {
        return queryService.getRiderNotificationStatus(riderId);
    }

    @GetMapping("/events/{eventId}/receipt")
    public EventDeliveryReceiptDto getEventDeliveryReceipt(@PathVariable UUID eventId) {
        return queryService.getEventDeliveryReceipt(eventId);
    }
}
