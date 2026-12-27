package com.OrderYourFood.RestaurantService.dto;

import com.OrderYourFood.RestaurantService.entity.FoodCategory;
import com.OrderYourFood.RestaurantService.entity.FoodItem;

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
    public static FoodItemWrapper from(FoodItem foodItem){
        List<QtyDetailWrapper> qtyList = foodItem.getQtyDetailList().stream()
                .map(QtyDetailWrapper::from)
                .toList();
        return new FoodItemWrapper(
                foodItem.getRestaurant().getId(), foodItem.getId(),foodItem.getName(),
                foodItem.getDescription(),foodItem.isVeg(), foodItem.getRating(),
                foodItem.getReviewCount(), foodItem.getProteinGramsPerServing(),
                foodItem.getCaloriesPerServing(), foodItem.getServingSizeGrams(),
                foodItem.getStockAvailable(), qtyList, foodItem.getCategories()
        );
    }

}
