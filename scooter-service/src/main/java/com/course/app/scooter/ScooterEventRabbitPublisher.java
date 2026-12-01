package com.course.app.scooter;

import com.course.common.dto.ScooterEventDto;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.Locale;

@Component
public class ScooterEventRabbitPublisher {

    private final RabbitTemplate rabbitTemplate;

    public ScooterEventRabbitPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publish(ScooterEventDto event) {
        String routingKey = "scooter.events." + event.eventType().toLowerCase(Locale.ROOT);
        rabbitTemplate.convertAndSend(ScooterRabbitConfiguration.EXCHANGE, routingKey, event);
    }
}
