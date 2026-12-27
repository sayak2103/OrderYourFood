package com.OrderYourFood.OrderService.dto;


import com.OrderYourFood.OrderService.entity.OrderAddons;

import java.util.UUID;

public record AddonsWrapper(UUID restaurantId, UUID id, double price, String quantity, String name) {

    public static AddonsWrapper from(UUID rId, OrderAddons orderAddons) {
        return new AddonsWrapper(rId, orderAddons.getAddonId(),
                orderAddons.getPrice(), orderAddons.getQuantity(),
                orderAddons.getName());
    }
}
