package com.course.app.integration.adapter;

import com.course.common.dto.EventDeliveryReceiptDto;
import com.course.common.dto.RiderNotificationStatusDto;
import com.course.common.dto.ScooterAlertSummaryDto;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

import java.util.UUID;

@HttpExchange("/api/notifications")
public interface NotificationHttpClient {

    @GetExchange("/scooters/{scooterId}/alerts")
    ScooterAlertSummaryDto getScooterAlertSummary(@PathVariable("scooterId") UUID scooterId);

    @GetExchange("/riders/{riderId}/status")
    RiderNotificationStatusDto getRiderNotificationStatus(@PathVariable("riderId") UUID riderId);

    @GetExchange("/events/{eventId}/receipt")
    EventDeliveryReceiptDto getEventDeliveryReceipt(@PathVariable("eventId") UUID eventId);
}
