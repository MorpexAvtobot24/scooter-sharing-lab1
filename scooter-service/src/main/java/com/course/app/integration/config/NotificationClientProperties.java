package com.course.app.integration.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.Locale;

@Validated
@ConfigurationProperties(prefix = "clients.notification")
public class NotificationClientProperties {

    @NotBlank
    private String transport = "http";
    @Valid
    private final Http http = new Http();
    @Valid
    private final Grpc grpc = new Grpc();

    @AssertTrue(message = "clients.notification.transport must be either http or grpc")
    public boolean isTransportSupported() {
        return transport != null
                && (transport.equalsIgnoreCase("http") || transport.equalsIgnoreCase("grpc"));
    }

    public String getTransport() {
        return transport;
    }

    public void setTransport(String transport) {
        this.transport = transport;
    }

    public String normalizedTransport() {
        return transport.toLowerCase(Locale.ROOT);
    }

    public Http getHttp() {
        return http;
    }

    public Grpc getGrpc() {
        return grpc;
    }

    public static class Http {
        @NotBlank
        private String baseUrl = "http://localhost:8082";
        @Min(1)
        private int connectTimeoutMs = 1500;
        @Min(1)
        private int readTimeoutMs = 2000;

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }

        public int getConnectTimeoutMs() {
            return connectTimeoutMs;
        }

        public void setConnectTimeoutMs(int connectTimeoutMs) {
            this.connectTimeoutMs = connectTimeoutMs;
        }

        public int getReadTimeoutMs() {
            return readTimeoutMs;
        }

        public void setReadTimeoutMs(int readTimeoutMs) {
            this.readTimeoutMs = readTimeoutMs;
        }
    }

    public static class Grpc {
        @NotBlank
        private String host = "localhost";
        @Min(1)
        private int port = 9090;
        @Min(1)
        private long deadlineMs = 2000;

        public String getHost() {
            return host;
        }

        public void setHost(String host) {
            this.host = host;
        }

        public int getPort() {
            return port;
        }

        public void setPort(int port) {
            this.port = port;
        }

        public long getDeadlineMs() {
            return deadlineMs;
        }

        public void setDeadlineMs(long deadlineMs) {
            this.deadlineMs = deadlineMs;
        }
    }
}
