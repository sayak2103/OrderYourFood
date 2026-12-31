package com.OrderYourFood.OrderService.dto;


import com.OrderYourFood.OrderService.entity.OrderAddons;
import com.OrderYourFood.OrderService.entity.OrderItem;

import java.util.List;
import java.util.UUID;

public record CartItemInfoRequest(UUID cartItemId, UUID foodItemId, UUID qtyDetailId, List<UUID> addonsList,
                                  double groupQuantity ) {
    public static CartItemInfoRequest from(CartItemInfoResponse cartItem) {
        return new CartItemInfoRequest(cartItem.cartItemId(), cartItem.foodItemId(),cartItem.qtyDetailId(),
                cartItem.addonsList().stream().map(AddonsWrapper::id).toList(),
                cartItem.groupQuantity()
                );
    }
    public static CartItemInfoRequest from(OrderItem item) {
        return new CartItemInfoRequest(null, item.getFoodItemId(),item.getQtyDetailId(),
                item.getAddonsList().stream().map(OrderAddons::getAddonId).toList(),
                item.getGroupQuantity()
        );
    }
}
