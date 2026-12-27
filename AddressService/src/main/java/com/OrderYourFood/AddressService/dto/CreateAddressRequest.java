package com.OrderYourFood.AddressService.dto;

import com.OrderYourFood.AddressService.entity.EntityType;

import java.util.UUID;

public record CreateAddressRequest(String longAddress,
                                   UUID entityId,
                                   EntityType entityType,
                                   String landmark,
                                   String pincode, String district, String state,
                                   double latitude, double longitude
) {
}
