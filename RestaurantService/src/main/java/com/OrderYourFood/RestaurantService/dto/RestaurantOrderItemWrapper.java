package com.OrderYourFood.RestaurantService.dto;

import com.OrderYourFood.RestaurantService.entity.RestaurantOrderItem;

import java.util.List;
import java.util.UUID;

public record RestaurantOrderItemWrapper(
        UUID restaurantOrderId, UUID foodItemId, String foodItemName,
        boolean isVeg, UUID qtyDetailId, String qtyDetailName, double quantity,
        String quantityUnit, double price, List<UUID> addonsList,
        double totalPrice, double prepTime, double groupQuantity
) {
    public static RestaurantOrderItemWrapper from(RestaurantOrderItem item){
        return new RestaurantOrderItemWrapper(
                item.getRestaurantOrder().getId(),item.getFoodItemId(), item.getFoodItemName(),
                item.isVeg(), item.getQtyDetailId(), item.getQtyDetailName(), item.getQuantity(),
                item.getQuantityUnit(), item.getPrice(), item.getAddonsList(),
                item.getTotalPrice(), item.getPrepTime(), item.getGroupQuantity()
        );
    }
}
