package com.OrderYourFood.RestaurantService.dto;


import java.util.UUID;

public record CreateFoodItemRequest (
        UUID restaurantId, String name, String description, boolean isVeg,
        double proteinGramsPerServing, double caloriesPerServing,
        double servingSizeGrams, double stockAvailable
){
}
