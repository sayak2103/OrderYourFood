package com.OrderYourFood.UserService.dto;


public record AddressDetails(String longAddress,
                           String landmark,
                           String pincode, String district, String state,
                           double latitude, double longitude
) {
}
