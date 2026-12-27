package com.OrderYourFood.RestaurantService.dto;

import com.OrderYourFood.RestaurantService.entity.Addons;

import java.util.UUID;

public record AddonsWrapper(UUID restaurandId, UUID id, double price, String quantity, String name) {
    public static AddonsWrapper from(Addons addons){
        return new AddonsWrapper(addons.getRestaurant().getId(),
                addons.getId(),addons.getPrice(),addons.getQuantity(),addons.getName());
    }

}
