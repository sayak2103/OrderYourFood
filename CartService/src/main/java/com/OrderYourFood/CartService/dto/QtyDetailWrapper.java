package com.OrderYourFood.CartService.dto;


import java.util.UUID;

public record QtyDetailWrapper(
        UUID foodItemId, UUID id,
        String name, double quantity,
        String quantityUnit, double price
) {

}
