package com.OrderYourFood.DeliveryService.dto;

import java.time.Instant;
import java.util.UUID;

public record DriverLocationResponse(
        UUID orderId,
        UUID driverId,
        double latitude,
        double longitude,
//        double headingDeg,
//        double speedMps,
//        double accuracyMtrs,
//        String capturedAt,
//        double seq,
        Instant updatedAt
) {}
