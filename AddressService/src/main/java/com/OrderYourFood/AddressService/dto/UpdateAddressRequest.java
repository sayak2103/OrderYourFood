package com.OrderYourFood.AddressService.dto;

import java.util.UUID;

public record UpdateAddressRequest(UUID entityId,
                                   UUID id,
                                   String longAddress,
                                   String landmark,
                                   String pincode, String district, String state,
                                   double latitude, double longitude
) {
}
