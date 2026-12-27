package com.OrderYourFood.PaymentService.dto;

import java.util.List;
import java.util.UUID;

public record PaymentRequest(UUID userId, List<UUID> orderIds, double amount, UUID idempotenceKey) {
}
