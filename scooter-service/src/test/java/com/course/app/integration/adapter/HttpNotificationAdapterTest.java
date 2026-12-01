package com.course.app.integration.adapter;

import com.course.app.integration.exception.RemoteResourceNotFoundException;
import com.course.app.integration.exception.RemoteServiceUnavailableException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class HttpNotificationAdapterTest {

    private final NotificationHttpClient client = mock(NotificationHttpClient.class);
    private final HttpNotificationAdapter adapter = new HttpNotificationAdapter(client);
    private final UUID scooterId = UUID.randomUUID();

    @Test
    void mapsHttp404ToDomainNotFound() {
        when(client.getScooterAlertSummary(scooterId))
                .thenThrow(HttpClientErrorException.create(
                        HttpStatus.NOT_FOUND, "missing", HttpHeaders.EMPTY, new byte[0], StandardCharsets.UTF_8));

        assertThrows(RemoteResourceNotFoundException.class, () -> adapter.getScooterAlertSummary(scooterId));
    }

    @Test
    void mapsHttp5xxAndTimeoutsToDomainUnavailable() {
        when(client.getScooterAlertSummary(scooterId)).thenThrow(
                HttpServerErrorException.create(
                        HttpStatus.SERVICE_UNAVAILABLE, "offline",
                        HttpHeaders.EMPTY, new byte[0], StandardCharsets.UTF_8),
                new ResourceAccessException("read timed out"));
        assertThrows(RemoteServiceUnavailableException.class, () -> adapter.getScooterAlertSummary(scooterId));
        RemoteServiceUnavailableException exception = assertThrows(
                RemoteServiceUnavailableException.class, () -> adapter.getScooterAlertSummary(scooterId));
        assertTrue(exception.getCause() instanceof ResourceAccessException);
    }
}
