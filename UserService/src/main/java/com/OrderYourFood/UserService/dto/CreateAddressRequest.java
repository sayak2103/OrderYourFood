package com.OrderYourFood.UserService.dto;

import com.OrderYourFood.UserService.entity.EntityType;

import java.util.UUID;

public record CreateAddressRequest(String longAddress,
                                   UUID entityId ,
                                   EntityType entityType,
                                   String landmark,
                                   String pincode, String district, String state,
                                   double latitude, double longitude
) {
    public static CreateAddressRequest from(UUID userId, EntityType entityType, AddressDetails details){
        return new CreateAddressRequest(
                details.longAddress(), userId, entityType, details.landmark(),
                details.pincode(), details.district(), details.state(), details.latitude(), details.longitude()
        );
    }
}
