package com.OrderYourFood.OrderService.dto;

import com.OrderYourFood.OrderService.entity.PaymentStatus;

import java.util.List;
import java.util.UUID;

public record PaymentWrapper(UUID paymentId, UUID userId, List<UUID> orderIds, UUID idempotenceKey, double amount, PaymentStatus status) {

}
