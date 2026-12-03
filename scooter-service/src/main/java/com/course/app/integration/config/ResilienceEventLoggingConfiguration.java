package com.course.app.integration.config;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ResilienceEventLoggingConfiguration {

    private static final Logger log = LoggerFactory.getLogger(ResilienceEventLoggingConfiguration.class);

    @Bean
    ApplicationRunner resilienceEventLogging(RetryRegistry retryRegistry,
                                             CircuitBreakerRegistry circuitBreakerRegistry) {
        retryRegistry.getEventPublisher().onEntryAdded(event -> registerRetry(event.getAddedEntry()));
        retryRegistry.getAllRetries().forEach(this::registerRetry);
        circuitBreakerRegistry.getEventPublisher()
                .onEntryAdded(event -> registerCircuitBreaker(event.getAddedEntry()));
        circuitBreakerRegistry.getAllCircuitBreakers().forEach(this::registerCircuitBreaker);
        return args -> { };
    }

    private void registerRetry(Retry retry) {
        retry.getEventPublisher().onRetry(event ->
                log.warn("Retry '{}' attempt {} after {}",
                        event.getName(), event.getNumberOfRetryAttempts(), event.getLastThrowable().toString()));
    }

    private void registerCircuitBreaker(CircuitBreaker circuitBreaker) {
        circuitBreaker.getEventPublisher().onStateTransition(event ->
                log.info("Circuit breaker '{}' changed state: {}",
                        event.getCircuitBreakerName(), event.getStateTransition()));
    }
}
