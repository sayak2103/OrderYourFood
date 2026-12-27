package com.OrderYourFood.OrderService.service;

import com.OrderYourFood.OrderService.dto.NotificationEventDto;
import com.OrderYourFood.OrderService.dto.OrderWrapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class NotificationPublisher {

    @Value("${spring.data.redis.notification_key}")
    private String REDIS_NOTIFICATION_CHANNEL;

    private final RedisTemplate<String, NotificationEventDto> redisTemplate;

    public NotificationPublisher(RedisTemplate<String, NotificationEventDto> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void broadcastUpdate(NotificationEventDto payload) {
        redisTemplate.convertAndSend(REDIS_NOTIFICATION_CHANNEL, payload);
    }

    public void createAndSendNotification(OrderWrapper order) {
        Map<String, Object> data = new HashMap<>();
        data.put("orderId", order.orderId());
        data.put("restaurantId", order.restaurantId());
        data.put("items", order.orderItemList());
        data.put("amount", order.amount());
        data.put("deliveryId", order.deliveryId());

        NotificationEventDto customerEvent = new NotificationEventDto(
                UUID.randomUUID().toString(),
                order.userId().toString(),
                "CUSTOMER",
                "ORDER_STAGE",
                order.status().name(),
                "",
                data,
                Instant.now()
        );
        broadcastUpdate(customerEvent);

        if (order.status().name().equals("PAYMENT_COMPLETED") || order.status().name().equals("CANCELLED")) {
            NotificationEventDto restaurantEvent = new NotificationEventDto(
                    UUID.randomUUID().toString(),
                    order.restaurantId().toString(),
                    "RESTAURANT",
                    "RESTAURANT_ORDER_UPDATE",
                    order.status().name(),
                    "",
                    data,
                    Instant.now()
            );
            broadcastUpdate(restaurantEvent);
        }
    }
}
