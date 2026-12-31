package com.OrderYourFood.OrderService.dto;


import com.OrderYourFood.OrderService.entity.OrderItem;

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
    public static CartItemInfoResponse from(OrderItem ot){
        return new CartItemInfoResponse(
                null,
                ot.getOrder().getRestaurantId(),null, ot.getFoodItemName(),
                ot.isVeg(), ot.getProteinGramsPerServing(), ot.getCaloriesPerServing(),
                ot.getServingSizeGrams(), null, ot.getQtyDetailName(), ot.getQuantity(),
                ot.getQuantityUnit(), ot.getPrice(),
                ot.getAddonsList().stream()
                        .map((a)->
                                AddonsWrapper.from(ot.getOrder().getRestaurantId(),a)
                        ).toList(),
                ot.getTotalPrice(),
                ot.getPrepTime(), ot.getGroupQuantity()
        );
    }
}
