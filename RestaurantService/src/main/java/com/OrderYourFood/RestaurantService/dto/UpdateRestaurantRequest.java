package com.OrderYourFood.RestaurantService.dto;

import java.time.LocalTime;
import java.util.UUID;

public record UpdateRestaurantRequest(
        UUID restaurant_id,
        String title, String subTitle, String imageUrl,
        LocalTime[] openTime, LocalTime[] closeTime,
        String longAddress,
        String landmark,
        String pincode, String district, String state,
        double latitude, double longitude
) {
}
