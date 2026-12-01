package com.course.notification;

import com.course.common.dto.EventDeliveryReceiptDto;
import com.course.common.dto.RiderNotificationStatusDto;
import com.course.common.dto.ScooterAlertSummaryDto;
import com.course.common.grpc.EventDeliveryReceiptRequest;
import com.course.common.grpc.EventDeliveryReceiptResponse;
import com.course.common.grpc.NotificationQueryServiceGrpc;
import com.course.common.grpc.RiderNotificationStatusRequest;
import com.course.common.grpc.RiderNotificationStatusResponse;
import com.course.common.grpc.ScooterAlertSummaryRequest;
import com.course.common.grpc.ScooterAlertSummaryResponse;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.stub.StreamObserver;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class NotificationQueryGrpcService extends NotificationQueryServiceGrpc.NotificationQueryServiceImplBase {

    private final NotificationEventStore eventStore;

    public NotificationQueryGrpcService(NotificationEventStore eventStore) {
        this.eventStore = eventStore;
    }

    @Override
    public void getScooterAlertSummary(
            ScooterAlertSummaryRequest request,
            StreamObserver<ScooterAlertSummaryResponse> responseObserver) {
        withUuid(request.getScooterId(), "scooterId", responseObserver,
                scooterId -> eventStore.findScooterAlertSummary(scooterId)
                        .map(this::toProto)
                        .orElseThrow(() -> notFound("Alert summary for scooter " + scooterId + " was not found")));
    }

    @Override
    public void getRiderNotificationStatus(
            RiderNotificationStatusRequest request,
            StreamObserver<RiderNotificationStatusResponse> responseObserver) {
        withUuid(request.getRiderId(), "riderId", responseObserver,
                riderId -> eventStore.findRiderNotificationStatus(riderId)
                        .map(this::toProto)
                        .orElseThrow(() -> notFound("Notification status for rider " + riderId + " was not found")));
    }

    @Override
    public void getEventDeliveryReceipt(
            EventDeliveryReceiptRequest request,
            StreamObserver<EventDeliveryReceiptResponse> responseObserver) {
        withUuid(request.getEventId(), "eventId", responseObserver,
                eventId -> eventStore.findDeliveryReceipt(eventId)
                        .map(this::toProto)
                        .orElseThrow(() -> notFound("Delivery receipt for event " + eventId + " was not found")));
    }

    private static <T> void withUuid(
            String value,
            String field,
            StreamObserver<T> responseObserver,
            java.util.function.Function<UUID, T> operation) {
        try {
            T response = operation.apply(UUID.fromString(value));
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (StatusRuntimeException exception) {
            responseObserver.onError(exception);
        } catch (IllegalArgumentException exception) {
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription("Invalid " + field)
                    .withCause(exception)
                    .asRuntimeException());
        } catch (RuntimeException exception) {
            responseObserver.onError(Status.INTERNAL
                    .withDescription("Notification query failed")
                    .withCause(exception)
                    .asRuntimeException());
        }
    }

    private static RuntimeException notFound(String description) {
        return Status.NOT_FOUND.withDescription(description).asRuntimeException();
    }

    private ScooterAlertSummaryResponse toProto(ScooterAlertSummaryDto summary) {
        return ScooterAlertSummaryResponse.newBuilder()
                .setScooterId(summary.scooterId().toString())
                .setAlertCount(summary.alertCount())
                .setStatus(summary.status())
                .build();
    }

    private RiderNotificationStatusResponse toProto(RiderNotificationStatusDto status) {
        return RiderNotificationStatusResponse.newBuilder()
                .setRiderId(status.riderId().toString())
                .setNotificationsActive(status.notificationsActive())
                .setWarningLimit(status.warningLimit())
                .build();
    }

    private EventDeliveryReceiptResponse toProto(EventDeliveryReceiptDto receipt) {
        return EventDeliveryReceiptResponse.newBuilder()
                .setEventId(receipt.eventId().toString())
                .setDeliveryStatus(receipt.deliveryStatus())
                .setDeliveredAt(receipt.deliveredAt().toString())
                .setMessage(receipt.message())
                .build();
    }

}
