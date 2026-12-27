package com.OrderYourFood.RestaurantService.dto;

import com.OrderYourFood.RestaurantService.entity.EntityType;

import java.time.LocalTime;

public record CreateRestaurantRequest(
        String title, String subTitle, String imageUrl,
        LocalTime[] openTime, LocalTime[] closeTime,
        String longAddress,
        String landmark,
        String pincode, String district, String state,
        double latitude, double longitude
) {
}
