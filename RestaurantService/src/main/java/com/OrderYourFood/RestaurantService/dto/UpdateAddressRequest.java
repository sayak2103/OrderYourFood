package com.OrderYourFood.RestaurantService.dto;

import java.util.UUID;

public record UpdateAddressRequest(UUID entityId,
                                   UUID id,
                                   String longAddress,
                                   String landmark,
                                   String pincode, String district, String state,
                                   double latitude, double longitude
) {
    public static UpdateAddressRequest from(UpdateRestaurantRequest req, UUID id){
        return new UpdateAddressRequest(
                req.restaurant_id(),id,req.longAddress(),req.landmark(),
                req.pincode(),req.district(),req.state(),req.latitude(),
                req.longitude()
        );
    }
}
