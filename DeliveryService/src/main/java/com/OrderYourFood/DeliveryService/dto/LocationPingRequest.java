package com.OrderYourFood.DeliveryService.dto;


public record LocationPingRequest(
        double latitude,
        double longitude,
        double headingDeg,
        double speedMps,
        double accuracyMtrs,
        String capturedAt,
        double seq
) {}