package com.OrderYourFood.DeliveryService.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record DriverCascadeState(
        UUID orderId,
        UUID deliveryId,
        List<UUID> top10DriverIds,
        int currentIndex,           // 0 to 9
        Instant currentOfferExpiresAt
) {}