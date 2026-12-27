package com.OrderYourFood.NotificationService.dto;
import java.time.Instant;
import java.util.Map;

public record NotificationEventDto(
        String eventId,
        String recipientId,
        String recipientRole,
        String type,
        String title,
        String message,
        Map<String, Object> metadata,
        Instant timestamp
) {}

