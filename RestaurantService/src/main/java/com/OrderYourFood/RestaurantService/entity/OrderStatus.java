package com.OrderYourFood.RestaurantService.entity;

public enum OrderStatus {
    PROCESSING,
    PAYMENT_COMPLETED,
    PAYMENT_FAILED,
    PAYMENT_TIMEOUT,
    PAYMENT_REFUNDED,
    PREPAIRING,
    RESTAURANT_REJECTED,
    WAITING_FOR_PICKUP,
    OUT_FOR_DELIVERY,
    DELIVERED
}
