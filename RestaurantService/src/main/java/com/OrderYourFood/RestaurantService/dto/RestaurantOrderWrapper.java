package com.OrderYourFood.RestaurantService.dto;

import com.OrderYourFood.RestaurantService.entity.RestaurantOrder;
import com.OrderYourFood.RestaurantService.entity.RestaurantOrderStatus;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

public record RestaurantOrderWrapper(
        UUID restaurantId, UUID orderId,UUID userId, UUID idempotenceKey,
        List<RestaurantOrderItemWrapper> orderItemList, Duration preperationTime, double amount,
        RestaurantOrderStatus status
) {
    public static RestaurantOrderWrapper from(RestaurantOrder order){
        return new RestaurantOrderWrapper(
                order.getRestaurantId(), order.getOrderId(),order.getUserId(), order.getIdempotenceKey(),
                order.getOrderItemList().stream().map(RestaurantOrderItemWrapper::from).toList(),
                order.getPreperationTime(), order.getAmount(), order.getStatus()
        );
    }
}
