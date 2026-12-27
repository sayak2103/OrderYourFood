package com.OrderYourFood.NotificationService.service;

import com.OrderYourFood.NotificationService.dto.NotificationEventDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class NotificationSubscriber {

    private static final Logger log = LoggerFactory.getLogger(NotificationSubscriber.class);

    private final SseEmitterService sseEmitterService;

    public NotificationSubscriber(SseEmitterService sseEmitterService) {
        this.sseEmitterService = sseEmitterService;
    }

    // Method name MUST match the string passed to MessageListenerAdapter ("onMessage")
    public void onMessage(NotificationEventDto event) {
        log.info("Received notification event from Redis: {}", event);

        if ("ALL".equalsIgnoreCase(event.recipientId())) {
            sseEmitterService.sendToAll(event);
        } else {
            sseEmitterService.sendToUser(event.recipientId(), event);
        }
    }
}
