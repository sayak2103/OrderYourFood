package com.OrderYourFood.NotificationService.dto;

import java.time.Instant;
import java.util.UUID;

public record DeliveryWrapper(
        UUID deliveryId,
        UUID orderId,
        UUID customerId,
        UUID restaurantId,
        UUID driverId,
        DeliveryStatus status,
        String pickupAddress,
        double pickupLat,
        double pickupLng,
        String dropoffAddress,
        double dropoffLat,
        double dropoffLng,
        double deliveryCharge,
        String deliveryOtp, // Only expose to Customer UI, mask for Driver UI!
        Instant assignedAt,
        Instant pickedUpAt,
        Instant deliveredAt
) {
}
