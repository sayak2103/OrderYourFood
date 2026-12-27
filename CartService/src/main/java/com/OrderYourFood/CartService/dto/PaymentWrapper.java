package com.OrderYourFood.CartService.dto;

import com.OrderYourFood.CartService.entity.PaymentStatus;

import java.util.List;
import java.util.UUID;

public record PaymentWrapper(UUID paymentId, UUID userId, List<UUID> orderIds, UUID idempotenceKey, double amount, PaymentStatus status) {

}
