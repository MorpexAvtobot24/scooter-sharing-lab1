package com.course.notification;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import org.springframework.context.SmartLifecycle;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicBoolean;

public class NotificationGrpcServerLifecycle implements SmartLifecycle {

    private final Server server;
    private final AtomicBoolean running = new AtomicBoolean();

    public NotificationGrpcServerLifecycle(NotificationQueryGrpcService service, int port) {
        this.server = ServerBuilder.forPort(port).addService(service).build();
    }

    @Override
    public void start() {
        if (running.compareAndSet(false, true)) {
            try {
                server.start();
            } catch (IOException exception) {
                running.set(false);
                throw new IllegalStateException("Unable to start notification gRPC server", exception);
            }
        }
    }

    @Override
    public void stop() {
        if (running.compareAndSet(true, false)) {
            server.shutdown();
            try {
                if (!server.awaitTermination(5, java.util.concurrent.TimeUnit.SECONDS)) {
                    server.shutdownNow();
                }
            } catch (InterruptedException exception) {
                server.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }

    @Override
    public void stop(Runnable callback) {
        stop();
        callback.run();
    }

    @Override
    public boolean isRunning() {
        return running.get();
    }

    @Override
    public boolean isAutoStartup() {
        return true;
    }

    @Override
    public int getPhase() {
        return Integer.MAX_VALUE;
    }

    public int getPort() {
        return server.getPort();
    }
}
