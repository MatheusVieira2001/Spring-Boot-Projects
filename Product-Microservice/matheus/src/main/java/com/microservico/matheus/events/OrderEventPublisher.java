package com.microservico.matheus.events;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import com.microservico.matheus.model.Pedido;

@Component
public class OrderEventPublisher {
    private final ApplicationEventPublisher applicationEventPublisher;

    public OrderEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }

    public void orderCreated(Pedido order) {
        applicationEventPublisher.publishEvent(OrderEvent.created(order));
    }

    public void orderStatusChanged(Pedido order) {
        applicationEventPublisher.publishEvent(OrderEvent.statusChanged(order));
    }
}
