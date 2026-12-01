package com.course.app.integration.config;

import com.course.app.integration.adapter.GrpcNotificationAdapter;
import com.course.app.integration.adapter.HttpNotificationAdapter;
import com.course.app.integration.adapter.NotificationQueryAdapter;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class NotificationClientConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(NotificationClientConfiguration.class);

    @Test
    void selectsHttpAdapterCaseInsensitively() {
        contextRunner.withPropertyValues("clients.notification.transport=HTTP").run(context ->
                assertThat(context.getBean("notificationQueryAdapter", NotificationQueryAdapter.class))
                        .isInstanceOf(HttpNotificationAdapter.class));
    }

    @Test
    void selectsGrpcAdapter() {
        contextRunner.withPropertyValues(
                "clients.notification.transport=grpc",
                "clients.notification.grpc.host=localhost",
                "clients.notification.grpc.port=9090").run(context ->
                assertThat(context.getBean("notificationQueryAdapter", NotificationQueryAdapter.class))
                        .isInstanceOf(GrpcNotificationAdapter.class));
    }

    @Test
    void defaultsToHttpAndUsesConfiguredTimeoutDefaults() {
        contextRunner.run(context -> {
            assertThat(context.getBean("notificationQueryAdapter", NotificationQueryAdapter.class))
                    .isInstanceOf(HttpNotificationAdapter.class);
            NotificationClientProperties properties = context.getBean(NotificationClientProperties.class);
            assertThat(properties.getHttp().getBaseUrl()).isEqualTo("http://localhost:8082");
            assertThat(properties.getHttp().getConnectTimeoutMs()).isEqualTo(1500);
            assertThat(properties.getHttp().getReadTimeoutMs()).isEqualTo(2000);
            assertThat(properties.getGrpc().getHost()).isEqualTo("localhost");
            assertThat(properties.getGrpc().getPort()).isEqualTo(9090);
            assertThat(properties.getGrpc().getDeadlineMs()).isEqualTo(2000);
        });
    }

    @Test
    void failsFastForUnsupportedOrBlankTransport() {
        contextRunner.withPropertyValues("clients.notification.transport=soap").run(context ->
                assertThat(context).hasFailed());
        contextRunner.withPropertyValues("clients.notification.transport=").run(context ->
                assertThat(context).hasFailed());
    }
}
