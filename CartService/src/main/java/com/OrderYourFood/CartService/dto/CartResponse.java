package com.OrderYourFood.CartService.dto;

import java.time.Duration;
import java.util.List;

public record CartResponse(List<CartItemInfoResponse> cartItemInfoResponseList,
                           double cartPrice, double cartPrepTime,
                           DeliveryInfo deliveryInfo){
    public record DeliveryInfo(
            String fromAddressString,
            double fromLatitude, double fromLongitude,
            String toAddressString,
            double toLatitude, double toLongitude,
            double distance, double deliveryCharge, Duration deliveryDuration
    ){}
    public static CartResponse from(List<CartItemInfoResponse> orders, DeliveryInfo deliveryInfo) {
        return new CartResponse(orders,
                orders.stream()
                        .map(CartItemInfoResponse::totalPrice)
                        .reduce(Double::sum).orElse(0.0),
                orders.stream()
                        .map(CartItemInfoResponse::totalPrice)
                        .reduce(Double::max).orElse(0.0),
                deliveryInfo
                );
    }
}
