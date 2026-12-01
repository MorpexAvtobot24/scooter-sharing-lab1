package com.course.app.scooter;

import com.course.common.dto.ScooterEventDto;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.support.AbstractPlatformTransactionManager;
import org.springframework.transaction.support.DefaultTransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

class ScooterEventRabbitPublisherTest {

    @Test
    void publishesOnlyAfterSuccessfulCommit() {
        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(TestConfiguration.class)) {
            RabbitTemplate rabbitTemplate = context.getBean(RabbitTemplate.class);
            clearInvocations(rabbitTemplate);
            ApplicationEventPublisher eventPublisher = context;
            TransactionTemplate transactions = new TransactionTemplate(
                    context.getBean(PlatformTransactionManager.class));
            ScooterEventDto event = event();

            transactions.execute(status -> {
                eventPublisher.publishEvent(event);
                verifyNoInteractions(rabbitTemplate);
                return null;
            });

            verify(rabbitTemplate).convertAndSend(
                    eq(ScooterRabbitConfiguration.EXCHANGE), anyString(), eq(event));
        }
    }

    @Test
    void doesNotPublishWhenTransactionRollsBack() {
        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(TestConfiguration.class)) {
            RabbitTemplate rabbitTemplate = context.getBean(RabbitTemplate.class);
            ApplicationEventPublisher eventPublisher = context;
            TransactionTemplate transactions = new TransactionTemplate(
                    context.getBean(PlatformTransactionManager.class));
            ScooterEventDto event = event();

            assertThrows(IllegalStateException.class, () -> transactions.execute(status -> {
                eventPublisher.publishEvent(event);
                throw new IllegalStateException("rollback");
            }));

            verify(rabbitTemplate, never()).convertAndSend(
                    eq(ScooterRabbitConfiguration.EXCHANGE), anyString(), eq(event));
        }
    }

    private static ScooterEventDto event() {
        return new ScooterEventDto(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "SCOOTER_CREATED",
                "Scooter created",
                Instant.now());
    }

    @Configuration
    @EnableTransactionManagement
    static class TestConfiguration {

        @Bean
        RabbitTemplate rabbitTemplate() {
            return mock(RabbitTemplate.class);
        }

        @Bean
        ScooterEventRabbitPublisher scooterEventRabbitPublisher(RabbitTemplate rabbitTemplate) {
            return new ScooterEventRabbitPublisher(rabbitTemplate);
        }

        @Bean
        PlatformTransactionManager transactionManager() {
            return new TestTransactionManager();
        }
    }

    private static final class TestTransactionManager extends AbstractPlatformTransactionManager {

        @Override
        protected Object doGetTransaction() {
            return new Object();
        }

        @Override
        protected void doBegin(Object transaction, TransactionDefinition definition) {
        }

        @Override
        protected void doCommit(DefaultTransactionStatus status) {
        }

        @Override
        protected void doRollback(DefaultTransactionStatus status) {
        }
    }
}
