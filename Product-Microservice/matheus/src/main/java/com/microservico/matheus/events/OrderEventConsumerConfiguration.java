package com.microservico.matheus.events;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile({"admin", "internal"})
public class OrderEventConsumerConfiguration {
    @Bean
    Queue orderEventsQueue(@Value("${delivery.events.queue}") String queueName) {
        return QueueBuilder.durable(queueName).build();
    }

    @Bean
    Binding orderEventsBinding(Queue orderEventsQueue, TopicExchange deliveryEventsExchange) {
        return BindingBuilder.bind(orderEventsQueue).to(deliveryEventsExchange).with("orders.#");
    }
}
