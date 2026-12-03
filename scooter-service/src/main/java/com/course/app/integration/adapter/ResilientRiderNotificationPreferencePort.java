package com.course.app.integration.adapter;

import com.course.app.integration.config.ResilienceFallback;
import com.course.app.integration.port.RiderNotificationPreferencePort;
import com.course.common.dto.RiderNotificationStatusDto;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@Primary
public class ResilientRiderNotificationPreferencePort implements RiderNotificationPreferencePort {

    private final NotificationQueryAdapter adapter;

    public ResilientRiderNotificationPreferencePort(NotificationQueryAdapter adapter) {
        this.adapter = adapter;
    }

    @Override
    @Retry(name = "notificationClient", fallbackMethod = "fallback")
    @CircuitBreaker(name = "notificationClient", fallbackMethod = "fallback")
    public RiderNotificationStatusDto getRiderNotificationStatus(UUID riderId) {
        return adapter.getRiderNotificationStatus(riderId);
    }

    private RiderNotificationStatusDto fallback(UUID riderId, Throwable exception) {
        return ResilienceFallback.rethrow(exception, "rider notification preference");
    }
}
