package com.microservico.matheus.controller;

import org.springframework.context.annotation.Profile;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import com.microservico.matheus.events.OrderEventStream;

@RestController
@Profile("admin")
public class AdminOrderEventsController {
    private final OrderEventStream orderEventStream;

    public AdminOrderEventsController(OrderEventStream orderEventStream) {
        this.orderEventStream = orderEventStream;
    }

    @GetMapping(value = "/api/admin/events", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter subscribe() {
        return orderEventStream.subscribe();
    }
}
