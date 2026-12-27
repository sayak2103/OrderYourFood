package com.OrderYourFood.DeliveryService.kafka;

import com.OrderYourFood.DeliveryService.dto.DriverOfferPayload;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class DriverOfferPublisher {

    private static final Logger log = LoggerFactory.getLogger(DriverOfferPublisher.class);

    @Value("${kafka.topics.driverOfferTopic}")
    private String driverOfferTopic;

    private final KafkaTemplate<String, DriverOfferPayload> kafkaTemplate;

    public DriverOfferPublisher(KafkaTemplate<String, DriverOfferPayload> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendOfferToDriver(UUID driverId, DriverOfferPayload payload) {
        log.info("Sending delivery offer for order {} to driver {} (forceAssigned={})",
                payload.orderId(), driverId, payload.isForceAssigned());
        kafkaTemplate.send(driverOfferTopic, driverId.toString(), payload);
    }
}
