package com.microservico.matheus.events;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@Profile({"storefront", "admin", "internal"})
public class OrderEventRelay {
    private static final Logger LOGGER = LoggerFactory.getLogger(OrderEventRelay.class);
    private final RabbitTemplate rabbitTemplate;
    private final String exchange;

    public OrderEventRelay(
            RabbitTemplate rabbitTemplate,
            @Value("${delivery.events.exchange:delivery.events}") String exchange) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publishAfterCommit(OrderEvent event) {
        String routingKey = switch (event.eventType()) {
            case "ORDER_CREATED" -> "orders.created";
            case "ORDER_STATUS_CHANGED" -> "orders.status";
            default -> throw new IllegalArgumentException("Unsupported order event: " + event.eventType());
        };
        rabbitTemplate.convertAndSend(exchange, routingKey, event);
        LOGGER.info("Published {} for order {} to RabbitMQ", event.eventType(), event.orderId());
    }
}
