package com.course.notification;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;

@Configuration
@ConditionalOnProperty(name = "grpc.server.enabled", havingValue = "true")
public class NotificationGrpcServerConfiguration {

    @Bean
    NotificationGrpcServerLifecycle notificationGrpcServerLifecycle(
            NotificationQueryGrpcService service,
            @Value("${grpc.server.port:9090}") int port) {
        return new NotificationGrpcServerLifecycle(service, port);
    }
}
