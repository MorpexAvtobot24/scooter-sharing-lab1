package com.course.notification;

import com.course.common.grpc.NotificationQueryServiceGrpc;
import com.course.common.grpc.ScooterAlertSummaryRequest;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NotificationGrpcServerTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(
                    NotificationEventStore.class,
                    NotificationQueryGrpcService.class,
                    NotificationGrpcServerConfiguration.class);

    @Test
    void grpcServerIsDisabledByDefault() {
        contextRunner.run(context -> {
            assertThat(context).hasNotFailed();
            assertThat(context).doesNotHaveBean(NotificationGrpcServerLifecycle.class);
        });
    }

    @Test
    void enabledServerStartsAndReturnsNotFoundForMissingQuery() {
        AtomicReference<NotificationGrpcServerLifecycle> lifecycleReference = new AtomicReference<>();
        contextRunner.withPropertyValues(
                "grpc.server.enabled=true",
                "grpc.server.port=0").run(context -> {
            assertThat(context).hasNotFailed();
            NotificationGrpcServerLifecycle lifecycle =
                    context.getBean(NotificationGrpcServerLifecycle.class);
            lifecycleReference.set(lifecycle);
            assertThat(lifecycle.isRunning()).isTrue();
            assertThat(lifecycle.getPort()).isPositive();

            ManagedChannel channel = ManagedChannelBuilder
                    .forAddress("localhost", lifecycle.getPort())
                    .usePlaintext()
                    .build();
            try {
                StatusRuntimeException exception = assertThrows(StatusRuntimeException.class, () ->
                        NotificationQueryServiceGrpc.newBlockingStub(channel)
                                .withDeadlineAfter(2, TimeUnit.SECONDS)
                                .getScooterAlertSummary(ScooterAlertSummaryRequest.newBuilder()
                                        .setScooterId(UUID.randomUUID().toString())
                                        .build()));
                assertEquals(Status.Code.NOT_FOUND, exception.getStatus().getCode());
            } finally {
                channel.shutdownNow();
            }
        });
        assertThat(lifecycleReference.get().isRunning()).isFalse();
    }
}
