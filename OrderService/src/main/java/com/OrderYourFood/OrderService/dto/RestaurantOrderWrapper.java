package com.OrderYourFood.OrderService.dto;

import com.OrderYourFood.OrderService.entity.RestaurantOrderStatus;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

public record RestaurantOrderWrapper(
        UUID restaurantId, UUID orderId,UUID userId, UUID idempotenceKey,
        List<RestaurantOrderItemWrapper> orderItemList, Duration preperationTime, double amount,
        RestaurantOrderStatus status
) {

}
