package com.OrderYourFood.AddressService.dto;

import java.time.Duration;

public record DeliveryInfo(
        String fromAddressString,
        double fromLatitude, double fromLongitude,
        String toAddressString,
        double toLatitude, double toLongitude,
        double distance, double deliveryCharge, Duration deliveryDuration
){}
