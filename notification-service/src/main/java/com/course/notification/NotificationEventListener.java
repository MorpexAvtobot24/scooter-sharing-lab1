package com.course.notification;

import com.course.common.dto.ScooterEventDto;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class NotificationEventListener {

    private final NotificationEventStore eventStore;

    public NotificationEventListener(NotificationEventStore eventStore) {
        this.eventStore = eventStore;
    }

    @RabbitListener(queues = "scooter.notifications.queue")
    public void receive(ScooterEventDto event) {
        eventStore.accept(event);
    }
}
