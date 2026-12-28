package com.OrderYourFood.RestaurantService.dto;

import com.OrderYourFood.RestaurantService.entity.Restaurant;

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
    public static RestaurantWrapper from(Restaurant restaurant, AddressWrapper addressWrapper, double distanceInKm){
        return new RestaurantWrapper(
                restaurant.getUserId(),restaurant.getId(), restaurant.isOpen(), restaurant.getTitle(), restaurant.getSubTitle(),
                restaurant.getImageUrl(), restaurant.getOpenTime(), restaurant.getCloseTime(),
                addressWrapper, restaurant.getMenu().stream().map(FoodItemWrapper::from).toList(),
                restaurant.getAddonsList().stream().map(AddonsWrapper::from).toList(),
                distanceInKm
        );
    }
}
