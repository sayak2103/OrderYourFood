package com.OrderYourFood.RestaurantService.dto;


import java.util.UUID;

public record CreateAddonsRequest(
        UUID restaurantId, double price, String quantity, String name
) {
}
