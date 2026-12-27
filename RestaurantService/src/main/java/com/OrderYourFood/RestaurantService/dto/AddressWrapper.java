package com.OrderYourFood.RestaurantService.dto;

import com.OrderYourFood.RestaurantService.entity.EntityType;

import java.util.UUID;

public record AddressWrapper(UUID id,
                             String longAddress,
                             UUID entityId,
                             EntityType entityType,
                             String landmark,
                             String pincode, String district, String state,
                             double latitude, double longitude
) {

}