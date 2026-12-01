package com.course.app.integration.config;

import com.course.app.integration.adapter.GrpcNotificationAdapter;
import com.course.app.integration.adapter.HttpNotificationAdapter;
import com.course.app.integration.adapter.NotificationHttpClient;
import com.course.app.integration.adapter.NotificationQueryAdapter;
import com.course.app.integration.port.EventDeliveryLookupPort;
import com.course.app.integration.port.RiderNotificationPreferencePort;
import com.course.app.integration.port.ScooterAlertSummaryPort;
import io.grpc.ManagedChannelBuilder;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

import java.net.http.HttpClient;
import java.time.Duration;

@Configuration
@EnableConfigurationProperties(NotificationClientProperties.class)
public class NotificationClientConfiguration {

    @Bean(destroyMethod = "close")
    NotificationQueryAdapter notificationQueryAdapter(NotificationClientProperties properties) {
        return switch (properties.normalizedTransport()) {
            case "http" -> new HttpNotificationAdapter(notificationHttpClient(properties));
            case "grpc" -> new GrpcNotificationAdapter(
                    ManagedChannelBuilder.forAddress(
                                    properties.getGrpc().getHost(), properties.getGrpc().getPort())
                            .usePlaintext()
                            .build(),
                    properties.getGrpc().getDeadlineMs());
            default -> throw new IllegalStateException(
                    "Unsupported notification transport: " + properties.getTransport());
        };
    }

    @Bean(destroyMethod = "")
    @Primary
    ScooterAlertSummaryPort scooterAlertSummaryPort(
            @Qualifier("notificationQueryAdapter") NotificationQueryAdapter adapter) {
        return adapter;
    }

    @Bean(destroyMethod = "")
    @Primary
    RiderNotificationPreferencePort riderNotificationPreferencePort(
            @Qualifier("notificationQueryAdapter") NotificationQueryAdapter adapter) {
        return adapter;
    }

    @Bean(destroyMethod = "")
    @Primary
    EventDeliveryLookupPort eventDeliveryLookupPort(
            @Qualifier("notificationQueryAdapter") NotificationQueryAdapter adapter) {
        return adapter;
    }

    private static NotificationHttpClient notificationHttpClient(NotificationClientProperties properties) {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(properties.getHttp().getConnectTimeoutMs()))
                .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofMillis(properties.getHttp().getReadTimeoutMs()));

        RestClient restClient = RestClient.builder()
                .baseUrl(properties.getHttp().getBaseUrl())
                .requestFactory(requestFactory)
                .build();
        HttpServiceProxyFactory proxyFactory = HttpServiceProxyFactory
                .builderFor(RestClientAdapter.create(restClient))
                .build();
        return proxyFactory.createClient(NotificationHttpClient.class);
    }
}
