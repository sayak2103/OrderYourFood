package com.OrderYourFood.NotificationService.service;

import com.OrderYourFood.NotificationService.dto.NotificationEventDto;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Component
public class DriverOfferNotificationConsumer {

    private final SseEmitterService sseEmitterService;

    public DriverOfferNotificationConsumer(SseEmitterService sseEmitterService) {
        this.sseEmitterService = sseEmitterService;
    }

    @KafkaListener(
            topics = "${kafka.topics.driverOfferTopic:driver-delivery-offers}",
            groupId = "notification-sse-#{T(java.util.UUID).randomUUID().toString()}"
    )
    public void onDriverOffer(
            @Header(KafkaHeaders.RECEIVED_KEY) String driverId,
            Map<String, Object> offerPayload) {
        NotificationEventDto event = new NotificationEventDto(
                UUID.randomUUID().toString(),
                driverId,
                "DELIVERY_PARTNER",
                "DELIVERY_OFFER",
                "New Delivery Request",
                "You have a new delivery offer!",
                offerPayload,
                Instant.now()
        );
        sseEmitterService.sendToUser(driverId, event);
    }
}
