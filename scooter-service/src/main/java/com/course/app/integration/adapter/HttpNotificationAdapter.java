package com.course.app.integration.adapter;

import com.course.app.integration.exception.RemoteResourceNotFoundException;
import com.course.app.integration.exception.RemoteServiceUnavailableException;
import com.course.common.dto.EventDeliveryReceiptDto;
import com.course.common.dto.RiderNotificationStatusDto;
import com.course.common.dto.ScooterAlertSummaryDto;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestClientException;

import java.util.UUID;
import java.util.function.Supplier;

public class HttpNotificationAdapter implements NotificationQueryAdapter {

    private final NotificationHttpClient client;

    public HttpNotificationAdapter(NotificationHttpClient client) {
        this.client = client;
    }

    @Override
    public ScooterAlertSummaryDto getScooterAlertSummary(UUID scooterId) {
        return execute(() -> client.getScooterAlertSummary(scooterId), "scooter alert summary");
    }

    @Override
    public RiderNotificationStatusDto getRiderNotificationStatus(UUID riderId) {
        return execute(() -> client.getRiderNotificationStatus(riderId), "rider notification status");
    }

    @Override
    public EventDeliveryReceiptDto getEventDeliveryReceipt(UUID eventId) {
        return execute(() -> client.getEventDeliveryReceipt(eventId), "event delivery receipt");
    }

    private static <T> T execute(Supplier<T> request, String resource) {
        try {
            return request.get();
        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode().value() == 404) {
                throw new RemoteResourceNotFoundException(resource + " was not found", exception);
            }
            throw new RemoteServiceUnavailableException(
                    "Notification service returned HTTP " + exception.getStatusCode().value(), exception);
        } catch (RestClientException exception) {
            throw new RemoteServiceUnavailableException("Notification service is unavailable", exception);
        }
    }
}
