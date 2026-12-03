package com.course.app.integration.config;

import com.course.app.integration.exception.CircuitBreakerOpenException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;

public final class ResilienceFallback {

    private ResilienceFallback() {
    }

    public static <T> T rethrow(Throwable exception, String portName) {
        if (exception instanceof CallNotPermittedException) {
            throw new CircuitBreakerOpenException(
                    "Circuit breaker 'notificationClient' is OPEN; " + portName + " request was rejected",
                    exception);
        }
        if (exception instanceof RuntimeException runtimeException) {
            throw runtimeException;
        }
        if (exception instanceof Error error) {
            throw error;
        }
        throw new IllegalStateException("Unexpected checked exception from " + portName, exception);
    }
}
