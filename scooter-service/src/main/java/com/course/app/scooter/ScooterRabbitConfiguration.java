package com.course.app.scooter;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ScooterRabbitConfiguration {

    public static final String EXCHANGE = "scooter.events.exchange";
    public static final String QUEUE = "scooter.notifications.queue";
    public static final String ROUTING_PATTERN = "scooter.events.#";

    @Bean
    TopicExchange scooterEventsExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    @Bean
    Queue scooterNotificationsQueue() {
        return QueueBuilder.durable(QUEUE).build();
    }

    @Bean
    Binding scooterNotificationsBinding(Queue scooterNotificationsQueue, TopicExchange scooterEventsExchange) {
        return BindingBuilder.bind(scooterNotificationsQueue)
                .to(scooterEventsExchange)
                .with(ROUTING_PATTERN);
    }

    @Bean
    Jackson2JsonMessageConverter rabbitMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    RabbitTemplate rabbitTemplate(
            ConnectionFactory connectionFactory,
            Jackson2JsonMessageConverter rabbitMessageConverter) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(rabbitMessageConverter);
        return rabbitTemplate;
    }
}
