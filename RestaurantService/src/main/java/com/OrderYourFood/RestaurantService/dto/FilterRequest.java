package com.OrderYourFood.RestaurantService.dto;

public record FilterRequest(
        double lat,
        double lng,
        double minRating,
        double maxDistanceKm,
        boolean isOpenNow,
        String state
        ) {

}
