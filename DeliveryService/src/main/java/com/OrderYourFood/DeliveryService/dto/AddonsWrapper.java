package com.OrderYourFood.DeliveryService.dto;


import java.util.UUID;

public record AddonsWrapper(UUID restaurantId, UUID id, double price, String quantity, String name) {
}
