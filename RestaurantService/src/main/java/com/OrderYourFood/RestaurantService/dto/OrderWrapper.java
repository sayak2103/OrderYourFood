package com.OrderYourFood.RestaurantService.dto;

import com.OrderYourFood.RestaurantService.entity.OrderStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record OrderWrapper(UUID orderId, UUID paymentId, UUID restaurantId, UUID userId, UUID deliveryId,
                           double amount, double itemCount, List<CartItemInfoResponse> orderItemList,
                           Instant prepCompleteTime,
                           OrderStatus status, String note, String otp
) {

}