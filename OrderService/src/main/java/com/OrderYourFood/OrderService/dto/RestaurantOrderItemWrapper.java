package com.OrderYourFood.OrderService.dto;


import java.util.List;
import java.util.UUID;

public record RestaurantOrderItemWrapper(
        UUID restaurantOrderId, UUID foodItemId, String foodItemName,
        boolean isVeg, UUID qtyDetailId, String qtyDetailName, double quantity,
        String quantityUnit, double price, List<AddonsWrapper> addonsList,
        double totalPrice, double prepTime, double groupQuantity
) {

}
