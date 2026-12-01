package com.course.app.integration.adapter;

import com.course.app.integration.exception.RemoteResourceNotFoundException;
import com.course.app.integration.exception.RemoteServiceUnavailableException;
import com.course.common.dto.EventDeliveryReceiptDto;
import com.course.common.dto.RiderNotificationStatusDto;
import com.course.common.dto.ScooterAlertSummaryDto;
import com.course.common.grpc.EventDeliveryReceiptRequest;
import com.course.common.grpc.NotificationQueryServiceGrpc;
import com.course.common.grpc.RiderNotificationStatusRequest;
import com.course.common.grpc.ScooterAlertSummaryRequest;
import io.grpc.ManagedChannel;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;

import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

public class GrpcNotificationAdapter implements NotificationQueryAdapter {

    private final ManagedChannel channel;
    private final NotificationQueryServiceGrpc.NotificationQueryServiceBlockingStub stub;
    private final long deadlineMs;

    public GrpcNotificationAdapter(ManagedChannel channel, long deadlineMs) {
        this(channel, NotificationQueryServiceGrpc.newBlockingStub(channel), deadlineMs);
    }

    GrpcNotificationAdapter(
            ManagedChannel channel,
            NotificationQueryServiceGrpc.NotificationQueryServiceBlockingStub stub,
            long deadlineMs) {
        this.channel = channel;
        this.stub = stub;
        this.deadlineMs = deadlineMs;
    }

    @Override
    public ScooterAlertSummaryDto getScooterAlertSummary(UUID scooterId) {
        return execute(() -> {
            var response = stub.withDeadlineAfter(deadlineMs, TimeUnit.MILLISECONDS)
                    .getScooterAlertSummary(ScooterAlertSummaryRequest.newBuilder()
                            .setScooterId(scooterId.toString())
                            .build());
            return new ScooterAlertSummaryDto(
                    UUID.fromString(response.getScooterId()), response.getAlertCount(), response.getStatus());
        }, "scooter alert summary");
    }

    @Override
    public RiderNotificationStatusDto getRiderNotificationStatus(UUID riderId) {
        return execute(() -> {
            var response = stub.withDeadlineAfter(deadlineMs, TimeUnit.MILLISECONDS)
                    .getRiderNotificationStatus(RiderNotificationStatusRequest.newBuilder()
                            .setRiderId(riderId.toString())
                            .build());
            return new RiderNotificationStatusDto(
                    UUID.fromString(response.getRiderId()),
                    response.getNotificationsActive(),
                    response.getWarningLimit());
        }, "rider notification status");
    }

    @Override
    public EventDeliveryReceiptDto getEventDeliveryReceipt(UUID eventId) {
        return execute(() -> {
            var response = stub.withDeadlineAfter(deadlineMs, TimeUnit.MILLISECONDS)
                    .getEventDeliveryReceipt(EventDeliveryReceiptRequest.newBuilder()
                            .setEventId(eventId.toString())
                            .build());
            return new EventDeliveryReceiptDto(
                    UUID.fromString(response.getEventId()),
                    response.getDeliveryStatus(),
                    Instant.parse(response.getDeliveredAt()),
                    response.getMessage());
        }, "event delivery receipt");
    }

    private static <T> T execute(Supplier<T> request, String resource) {
        try {
            return request.get();
        } catch (StatusRuntimeException exception) {
            if (exception.getStatus().getCode() == Status.Code.NOT_FOUND) {
                throw new RemoteResourceNotFoundException(resource + " was not found", exception);
            }
            throw new RemoteServiceUnavailableException(
                    "Notification gRPC service is unavailable: " + exception.getStatus().getCode(), exception);
        } catch (RuntimeException exception) {
            throw new RemoteServiceUnavailableException("Notification gRPC response is invalid", exception);
        }
    }

    @Override
    public void close() {
        channel.shutdown();
        try {
            if (!channel.awaitTermination(5, TimeUnit.SECONDS)) {
                channel.shutdownNow();
            }
        } catch (InterruptedException exception) {
            channel.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
