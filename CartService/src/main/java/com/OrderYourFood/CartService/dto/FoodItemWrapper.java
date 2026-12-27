package com.OrderYourFood.CartService.dto;

import com.OrderYourFood.CartService.entity.FoodCategory;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public record FoodItemWrapper(
        UUID restaurantId, UUID id, String name, String description, boolean isVeg,
        double rating, double reviewCount,
        double proteinGramsPerServing, double caloriesPerServing,
        double servingSizeGrams, double stockAvailable, List<QtyDetailWrapper> qtyDetailResponses,
        Set<FoodCategory> foodCategories
) {

}
