package com.OrderYourFood.PaymentService.dto;

import java.util.List;
import java.util.UUID;

public record RefundRequest(UUID userId, List<UUID> orderIds, UUID idempotenceKey, double amount) {
}
