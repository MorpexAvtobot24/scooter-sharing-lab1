package com.course.app.integration.adapter;

import com.course.app.integration.exception.CircuitBreakerOpenException;
import com.course.app.integration.exception.RemoteResourceNotFoundException;
import com.course.app.integration.exception.RemoteServiceUnavailableException;
import com.course.app.integration.port.ScooterAlertSummaryPort;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.boot.autoconfigure.quartz.QuartzAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockingDetails;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest(classes = ResilienceDecoratorTest.TestApplication.class)
class ResilienceDecoratorTest {

    @Autowired
    private ScooterAlertSummaryPort port;

    @Autowired
    private NotificationQueryAdapter adapter;

    @Autowired
    private CircuitBreakerRegistry circuitBreakerRegistry;

    @BeforeEach
    void resetResilienceState() {
        reset(adapter);
        circuitBreakerRegistry.circuitBreaker("notificationClient").reset();
    }

    @Test
    void retriesTemporaryFailureThreeTimes() {
        when(adapter.getScooterAlertSummary(any()))
                .thenThrow(new RemoteServiceUnavailableException("offline", null));

        assertThrows(RemoteServiceUnavailableException.class,
                () -> port.getScooterAlertSummary(UUID.randomUUID()));

        verify(adapter, times(3)).getScooterAlertSummary(any());
    }

    @Test
    void doesNotRetryNotFoundAndDoesNotCountItAsBreakerFailure() {
        when(adapter.getScooterAlertSummary(any()))
                .thenThrow(new RemoteResourceNotFoundException("missing"));

        assertThrows(RemoteResourceNotFoundException.class,
                () -> port.getScooterAlertSummary(UUID.randomUUID()));

        verify(adapter, times(1)).getScooterAlertSummary(any());
        assertEquals(0, circuitBreakerRegistry.circuitBreaker("notificationClient")
                .getMetrics().getNumberOfFailedCalls());
    }

    @Test
    void opensBreakerAndRejectsCallsWithoutInvokingAdapter() {
        when(adapter.getScooterAlertSummary(any()))
                .thenThrow(new RemoteServiceUnavailableException("offline", null));

        for (int attempt = 0; attempt < 5
                && circuitBreakerRegistry.circuitBreaker("notificationClient").getState()
                != CircuitBreaker.State.OPEN; attempt++) {
            try {
                port.getScooterAlertSummary(UUID.randomUUID());
            } catch (RemoteServiceUnavailableException | CircuitBreakerOpenException ignored) {
                // The failures are the inputs driving the state transition under test.
            }
        }

        CircuitBreaker circuitBreaker = circuitBreakerRegistry.circuitBreaker("notificationClient");
        assertEquals(CircuitBreaker.State.OPEN, circuitBreaker.getState());
        int callsBeforeRejectedRequest = mockingDetails(adapter).getInvocations().size();

        assertThrows(CircuitBreakerOpenException.class,
                () -> port.getScooterAlertSummary(UUID.randomUUID()));

        assertEquals(callsBeforeRejectedRequest, mockingDetails(adapter).getInvocations().size());
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration(exclude = {
            DataSourceAutoConfiguration.class,
            HibernateJpaAutoConfiguration.class,
            QuartzAutoConfiguration.class
    })
    @Import(ResilientScooterAlertSummaryPort.class)
    static class TestApplication {

        @Bean
        NotificationQueryAdapter notificationQueryAdapter() {
            return mock(NotificationQueryAdapter.class);
        }
    }
}
