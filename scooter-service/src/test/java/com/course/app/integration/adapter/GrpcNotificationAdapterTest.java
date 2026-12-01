package com.course.app.integration.adapter;

import com.course.app.integration.exception.RemoteResourceNotFoundException;
import com.course.app.integration.exception.RemoteServiceUnavailableException;
import com.course.common.grpc.NotificationQueryServiceGrpc;
import com.course.common.grpc.ScooterAlertSummaryRequest;
import io.grpc.ManagedChannel;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import org.junit.jupiter.api.Test;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Answers.RETURNS_SELF;

class GrpcNotificationAdapterTest {

    private final ManagedChannel channel = mock(ManagedChannel.class);
    private final NotificationQueryServiceGrpc.NotificationQueryServiceBlockingStub stub =
            mock(NotificationQueryServiceGrpc.NotificationQueryServiceBlockingStub.class, RETURNS_SELF);
    private final GrpcNotificationAdapter adapter = new GrpcNotificationAdapter(channel, stub, 2000);
    private final UUID scooterId = UUID.randomUUID();

    @Test
    void mapsGrpcNotFoundAndAddsDeadlineToCall() {
        when(stub.getScooterAlertSummary(any(ScooterAlertSummaryRequest.class)))
                .thenThrow(Status.NOT_FOUND.withDescription("missing").asRuntimeException());

        assertThrows(RemoteResourceNotFoundException.class, () -> adapter.getScooterAlertSummary(scooterId));
        verify(stub).withDeadlineAfter(2000, TimeUnit.MILLISECONDS);
    }

    @Test
    void mapsGrpcUnavailableAndDeadlineExceededToDomainUnavailable() {
        when(stub.getScooterAlertSummary(any(ScooterAlertSummaryRequest.class))).thenThrow(
                Status.UNAVAILABLE.asRuntimeException(),
                Status.DEADLINE_EXCEEDED.asRuntimeException());
        assertThrows(RemoteServiceUnavailableException.class, () -> adapter.getScooterAlertSummary(scooterId));
        assertThrows(RemoteServiceUnavailableException.class, () -> adapter.getScooterAlertSummary(scooterId));
    }
}
