package com.OrderYourFood.DeliveryService.kafka;

import com.OrderYourFood.DeliveryService.dto.DeliverySearchRequest;
import com.OrderYourFood.DeliveryService.service.DeliveryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class DeliveryRequestConsumer {

    private static final Logger log = LoggerFactory.getLogger(DeliveryRequestConsumer.class);
    private final DeliveryService deliveryService;

    public DeliveryRequestConsumer(DeliveryService deliveryService) {
        this.deliveryService = deliveryService;
    }

    @KafkaListener(
            topics = "${kafka.topics.deliverySearchTopic:deliverySearch}",
            groupId = "${spring.application.name}"
    )
    public void consumeDeliveryRequest(DeliverySearchRequest event) {
        log.info("Received delivery request from OrderService for orderId: {}", event.orderId());
        deliveryService.initiateDriverSearch(event);
    }
}