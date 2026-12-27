package com.OrderYourFood.PaymentService.dto;

import com.OrderYourFood.PaymentService.entity.Payment;
import com.OrderYourFood.PaymentService.entity.PaymentStatus;
import com.OrderYourFood.PaymentService.entity.Refund;

import java.util.List;
import java.util.UUID;

public record PaymentWrapper(UUID paymentId, UUID userId, List<UUID> orderIds, UUID idempotenceKey, double amount, PaymentStatus status) {
    public static PaymentWrapper from(Payment payment){
        return new PaymentWrapper(
                payment.getId(),payment.getUserId(),payment.getOrderIds(),payment.getIdempotenceKey(),payment.getAmount(),
                payment.getStatus()
        );
    }
    public static PaymentWrapper from(Refund refund){
        return new PaymentWrapper(
                refund.getId(),refund.getUserId(), refund.getOrderIds(), refund.getIdempotenceKey(), refund.getAmount(),
                PaymentStatus.SUCCESSFULL
        );
    }
}
