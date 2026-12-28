package com.OrderYourFood.CartService.dto;


import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public record RestaurantWrapper(
        UUID userId,UUID restaurantId, boolean isOpenNow,
        String title, String subTitle, String imageUrl,
        LocalTime[] openTime, LocalTime[] closeTime,
        AddressWrapper addressWrapper,
        List<FoodItemWrapper> menu,
        List<AddonsWrapper> addonsMenu,
        double distanceInKm
        ) {

}
