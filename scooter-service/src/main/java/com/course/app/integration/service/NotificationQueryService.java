package com.course.app.integration.service;

import com.course.app.integration.port.EventDeliveryLookupPort;
import com.course.app.integration.port.RiderNotificationPreferencePort;
import com.course.app.integration.port.ScooterAlertSummaryPort;
import com.course.common.dto.EventDeliveryReceiptDto;
import com.course.common.dto.RiderNotificationStatusDto;
import com.course.common.dto.ScooterAlertSummaryDto;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class NotificationQueryService {

    private final ScooterAlertSummaryPort alertSummaryPort;
    private final RiderNotificationPreferencePort riderPreferencePort;
    private final EventDeliveryLookupPort deliveryLookupPort;

    public NotificationQueryService(
            ScooterAlertSummaryPort alertSummaryPort,
            RiderNotificationPreferencePort riderPreferencePort,
            EventDeliveryLookupPort deliveryLookupPort) {
        this.alertSummaryPort = alertSummaryPort;
        this.riderPreferencePort = riderPreferencePort;
        this.deliveryLookupPort = deliveryLookupPort;
    }

    public ScooterAlertSummaryDto getScooterAlertSummary(UUID scooterId) {
        return alertSummaryPort.getScooterAlertSummary(scooterId);
    }

    public RiderNotificationStatusDto getRiderNotificationStatus(UUID riderId) {
        return riderPreferencePort.getRiderNotificationStatus(riderId);
    }

    public EventDeliveryReceiptDto getEventDeliveryReceipt(UUID eventId) {
        return deliveryLookupPort.getEventDeliveryReceipt(eventId);
    }
}
