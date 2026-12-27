package com.OrderYourFood.RestaurantService.dto;

import com.OrderYourFood.RestaurantService.entity.QtyDetail;

import java.util.UUID;

public record QtyDetailWrapper(
        UUID foodItemId, UUID id,
        String name, double quantity,
        String quantityUnit, double price
) {
    public static QtyDetailWrapper from(QtyDetail qtyDetail){
        return new QtyDetailWrapper(qtyDetail.getFoodItem().getId(),
                qtyDetail.getId(),qtyDetail.getName(),
                qtyDetail.getQuantity(), qtyDetail.getQuantityUnit(),
                qtyDetail.getPrice());
    }
}
