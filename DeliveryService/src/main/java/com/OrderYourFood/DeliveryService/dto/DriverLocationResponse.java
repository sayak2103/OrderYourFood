package com.OrderYourFood.DeliveryService.dto;

import java.time.Instant;
import java.util.UUID;

public record DriverLocationResponse(
        UUID orderId,
        UUID driverId,
        double latitude,
        double longitude,
        Instant updatedAt
) {}
