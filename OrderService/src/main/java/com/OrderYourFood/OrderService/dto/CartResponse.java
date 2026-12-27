package com.OrderYourFood.OrderService.dto;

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
}
