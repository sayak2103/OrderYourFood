package com.OrderYourFood.RestaurantService.dto;


import java.util.UUID;

public record CreateQtyDetailRequest(
        UUID foodItemId, String name, double quantity,
        String quantityUnit, double price, double stockPortionPerUnit
) {
}
