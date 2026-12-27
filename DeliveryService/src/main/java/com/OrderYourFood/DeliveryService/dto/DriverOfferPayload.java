package com.OrderYourFood.DeliveryService.dto;

import java.util.UUID;

public record DriverOfferPayload(
        UUID deliveryId,
        UUID orderId,
        String restaurantName,
        String pickupAddress,
        double pickupLat,
        double pickupLng,
        String dropoffAddress,
        double dropoffLat,
        double dropoffLng,
        double deliveryEarning,
        double distanceToRestaurantKm,
        int ttlSeconds,
        boolean isForceAssigned // True if this is the 10th driver fallback
) {}
