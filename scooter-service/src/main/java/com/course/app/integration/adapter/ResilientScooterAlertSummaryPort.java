package com.course.app.integration.adapter;

import com.course.app.integration.config.ResilienceFallback;
import com.course.app.integration.port.ScooterAlertSummaryPort;
import com.course.common.dto.ScooterAlertSummaryDto;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@Primary
public class ResilientScooterAlertSummaryPort implements ScooterAlertSummaryPort {

    private final NotificationQueryAdapter adapter;

    public ResilientScooterAlertSummaryPort(NotificationQueryAdapter adapter) {
        this.adapter = adapter;
    }

    @Override
    @Retry(name = "notificationClient", fallbackMethod = "fallback")
    @CircuitBreaker(name = "notificationClient", fallbackMethod = "fallback")
    public ScooterAlertSummaryDto getScooterAlertSummary(UUID scooterId) {
        return adapter.getScooterAlertSummary(scooterId);
    }

    private ScooterAlertSummaryDto fallback(UUID scooterId, Throwable exception) {
        return ResilienceFallback.rethrow(exception, "scooter alert summary");
    }
}
