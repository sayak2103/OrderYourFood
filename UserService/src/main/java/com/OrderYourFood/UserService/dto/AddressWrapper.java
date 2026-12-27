package com.OrderYourFood.UserService.dto;

import com.OrderYourFood.UserService.entity.EntityType;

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