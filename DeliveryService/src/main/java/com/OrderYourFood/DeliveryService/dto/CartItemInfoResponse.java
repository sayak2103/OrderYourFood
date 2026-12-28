package com.OrderYourFood.DeliveryService.dto;



import java.util.List;
import java.util.UUID;

public record CartItemInfoResponse(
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

}
