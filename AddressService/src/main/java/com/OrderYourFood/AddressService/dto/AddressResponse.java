package com.OrderYourFood.AddressService.dto;

import com.OrderYourFood.AddressService.entity.Address;
import com.OrderYourFood.AddressService.entity.EntityType;

import java.util.UUID;

public record AddressResponse(UUID id,
                              String longAddress,
                              UUID entityId,
                              EntityType entityType,
                              String landmark,
                              String pincode, String district, String state,
                              double latitude, double longitude
) {
    public static AddressResponse from(Address address){
        return new AddressResponse(
                address.getId(), address.getLongAddress(), address.getEntityId(),
                address.getEntityType(),address.getLandmark(),address.getPincode(),
                address.getDistrict(),address.getState(),
                address.getLatitude(), address.getLongitude()
        );
    }
}