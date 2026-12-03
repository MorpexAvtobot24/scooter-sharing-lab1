package com.course.app.error;

import com.course.app.integration.exception.RemoteResourceNotFoundException;
import com.course.app.integration.exception.RemoteServiceUnavailableException;
import com.course.app.integration.exception.CircuitBreakerOpenException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RemoteIntegrationErrorHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void mapsRemoteNotFoundAndUnavailableToTheirHttpStatuses() {
        ResponseEntity<ApiError> notFound =
                handler.handleRemoteNotFound(new RemoteResourceNotFoundException("missing"));
        ResponseEntity<ApiError> unavailable =
                handler.handleRemoteUnavailable(new RemoteServiceUnavailableException("offline", null));
        ResponseEntity<ApiError> open =
                handler.handleCircuitBreakerOpen(new CircuitBreakerOpenException("breaker open", null));

        assertEquals(HttpStatus.NOT_FOUND, notFound.getStatusCode());
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, unavailable.getStatusCode());
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, open.getStatusCode());
    }
}
