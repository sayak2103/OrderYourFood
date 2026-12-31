package com.OrderYourFood.CartService.dto;

import com.OrderYourFood.CartService.entity.CartItem;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public record CartItemInfoRequest(UUID cartItemId, UUID foodItemId, UUID qtyDetailId, List<UUID> addonsList,
                                  double groupQuantity) {
    public static CartItemInfoRequest from(CartItem cartItem) {
        return new CartItemInfoRequest(cartItem.getId(),
                cartItem.getFoodItemId(), cartItem.getQtyDetailId(),
                cartItem.getAddonList().stream().toList(), cartItem.getGroupQuantity()
        );
    }

    public static CartItemInfoRequest from(AddToCartRequest req){
        return  new CartItemInfoRequest(null,
                req.foodItemId(), req.qtyDetailId(), new ArrayList<>(), 1
        );
    }
}
