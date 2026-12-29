package com.OrderYourFood.NotificationService.service;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

@FeignClient("RESTAURANT-SERVICE")
public interface RestaurantConnection {
    @GetMapping("/restaurant/isAdmin/{restaurantId}")
    public boolean isRestuarantAdmin(
            @PathVariable("restaurantId") UUID restaurantId
    );
}
