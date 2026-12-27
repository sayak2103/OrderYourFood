package com.OrderYourFood.OrderService.kafka;

import com.OrderYourFood.OrderService.dto.DeliverySearchRequest;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Service
public class DeliverySearchEventPublisher {

    @Value("${kafka.topics.deliverySearch:deliverySearch}")
    private String deliverySearchTopic;

    public final KafkaTemplate<String, DeliverySearchRequest> kafka;

    public DeliverySearchEventPublisher(KafkaTemplate<String, DeliverySearchRequest> kafka) {
        this.kafka = kafka;
    }

    @Transactional
    public void publish(DeliverySearchRequest request) throws ExecutionException, InterruptedException, TimeoutException {
        kafka.send(deliverySearchTopic,request.orderId().toString(), request)
                .get(12, TimeUnit.SECONDS);
    }
}
