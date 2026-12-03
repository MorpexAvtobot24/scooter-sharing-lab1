package com.course.app.integration.adapter;

import com.course.app.integration.config.ResilienceFallback;
import com.course.app.integration.port.EventDeliveryLookupPort;
import com.course.common.dto.EventDeliveryReceiptDto;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@Primary
public class ResilientEventDeliveryLookupPort implements EventDeliveryLookupPort {

    private final NotificationQueryAdapter adapter;

    public ResilientEventDeliveryLookupPort(NotificationQueryAdapter adapter) {
        this.adapter = adapter;
    }

    @Override
    @Retry(name = "notificationClient", fallbackMethod = "fallback")
    @CircuitBreaker(name = "notificationClient", fallbackMethod = "fallback")
    public EventDeliveryReceiptDto getEventDeliveryReceipt(UUID eventId) {
        return adapter.getEventDeliveryReceipt(eventId);
    }

    private EventDeliveryReceiptDto fallback(UUID eventId, Throwable exception) {
        return ResilienceFallback.rethrow(exception, "event delivery lookup");
    }
}
