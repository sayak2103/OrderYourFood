package com.OrderYourFood.OrderService.dto;

import com.OrderYourFood.OrderService.entity.Order;
import com.OrderYourFood.OrderService.entity.OrderStage;
import com.OrderYourFood.OrderService.entity.OrderStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record OrderWrapper(UUID orderId, UUID paymentId, UUID restaurantId, UUID userId, UUID deliveryId,
                           double amount, double itemCount, List<CartItemInfoResponse> orderItemList,
                           Instant prepCompleteTime,
                           OrderStatus status, String note, String otp
                           ) {
    public static OrderWrapper from(Order order, OrderStage stage, boolean allowOtp){
        return new OrderWrapper(order.getId(),order.getPaymentId(),order.getRestaurantId(),order.getUserId(),
                order.getDeliveryId(),order.getAmount(),order.getItemCount(),
                order.getOrderItemList().stream()
                        .map(CartItemInfoResponse::from)
                        .toList(),order.getPrepCompleteTime(),
                stage.getStatus(), stage.getNote(),
                (allowOtp)? order.getOtp() : null
                );
    }
    public static OrderWrapper from(Order order, boolean allowOtp){
        OrderStage stage = order.getOrderStageList()
                .stream().filter(
                        OrderStage::isActive
                )
                .findFirst()
                .orElseThrow(
                        ()-> (new RuntimeException("No Active stage for the given order"))
                );
        return new OrderWrapper(order.getId(),order.getPaymentId(),order.getRestaurantId(),order.getUserId(),
                order.getDeliveryId(),order.getAmount(),order.getItemCount(),
                order.getOrderItemList().stream()
                        .map(CartItemInfoResponse::from)
                        .toList(),order.getPrepCompleteTime(),
                stage.getStatus(),stage.getNote(),
                (allowOtp)? order.getOtp() : null
        );
    }
}
