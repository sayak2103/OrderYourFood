package com.OrderYourFood.RestaurantService.dto;


import com.OrderYourFood.RestaurantService.entity.FoodItem;
import com.OrderYourFood.RestaurantService.entity.QtyDetail;

import java.util.List;
import java.util.UUID;

public record CartItemInfoResponse(
        UUID cartItemId,
        UUID restaurantId, UUID foodItemId, String foodItemName, boolean isVeg,
        double proteinGramsPerServing, double caloriesPerServing,
        double servingSizeGrams,
        UUID qtyDetailId,
        String qtyDetailName, double quantity,
        String quantityUnit, double price,
        List<AddonsWrapper> addonsList,
        double totalPrice,
        double prepTime,
        double groupQuantity
        ) {
    public static CartItemInfoResponse from(UUID cartItemId, FoodItem foodItem, QtyDetail qtyDetail,
                                            List<AddonsWrapper> addonsWrappers, double totalPrice,
                                            double prepTime, double groupQuantity) {
        return new CartItemInfoResponse(cartItemId,
                foodItem.getRestaurant().getId(), foodItem.getId(), foodItem.getName(), foodItem.isVeg(),
                foodItem.getProteinGramsPerServing(), foodItem.getCaloriesPerServing(), foodItem.getServingSizeGrams(),
                qtyDetail.getId(), qtyDetail.getName(), qtyDetail.getQuantity(), qtyDetail.getQuantityUnit(),
                qtyDetail.getPrice(), addonsWrappers, totalPrice, prepTime, groupQuantity
        );
    }
}
