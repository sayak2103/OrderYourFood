package com.OrderYourFood.DeliveryService.dto;

import java.time.Instant;
import java.util.UUID;

public record DeliverySearchRequest(
        UUID orderId,
        UUID customerId,
        UUID restaurantId,
        String restaurantName,
        String pickupAddress,
        double pickupLat,
        double pickupLng,
        String dropoffAddress,
        double dropoffLat,
        double dropoffLng,
        double deliveryCharge,
        long estimatedDeliveryDurationSeconds,
        Instant triggerAt
) {

}
