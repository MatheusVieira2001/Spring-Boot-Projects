package com.microservico.matheus.events;

import java.io.IOException;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.annotation.Profile;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Component
@Profile({"admin", "internal"})
public class OrderEventStream {
    private static final Logger LOGGER = LoggerFactory.getLogger(OrderEventStream.class);
    private final Set<SseEmitter> clients = new CopyOnWriteArraySet<>();

    public SseEmitter subscribe() {
        SseEmitter emitter = new SseEmitter(0L);
        clients.add(emitter);
        emitter.onCompletion(() -> clients.remove(emitter));
        emitter.onTimeout(() -> clients.remove(emitter));
        emitter.onError(error -> clients.remove(emitter));
        try {
            emitter.send(SseEmitter.event().comment("connected"));
        } catch (IOException exception) {
            clients.remove(emitter);
            emitter.completeWithError(exception);
            LOGGER.debug("Could not initialize order-event client", exception);
        }
        return emitter;
    }

    @RabbitListener(queues = "${delivery.events.queue}")
    public void broadcast(OrderEvent event) {
        LOGGER.info(
                "Received {} for order {} with {} connected SSE clients",
                event.eventType(),
                event.orderId(),
                clients.size());
        for (SseEmitter client : clients) {
            try {
                client.send(SseEmitter.event().name("order").data(event, MediaType.APPLICATION_JSON));
                LOGGER.info("Sent {} for order {} to an SSE client", event.eventType(), event.orderId());
            } catch (IOException | IllegalStateException exception) {
                clients.remove(client);
                client.completeWithError(exception);
                LOGGER.warn("Removed disconnected order-event client while sending order {}", event.orderId(), exception);
            }
        }
    }
}
