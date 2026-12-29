package com.OrderYourFood.OrderService.repository;

import com.OrderYourFood.OrderService.dto.CartItemInfoRequest;
import com.OrderYourFood.OrderService.dto.OrderWrapper;
import com.OrderYourFood.OrderService.dto.RestaurantOrderWrapper;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@FeignClient("RESTAURANT-SERVICE")
public interface RestaurantConnection {

    @PostMapping("/restaurant/order/new")
    public ResponseEntity<RestaurantOrderWrapper> createRestaurantOrder(
            @RequestHeader("Restaurant-Idempotence-Key") UUID idempotenceKey,
            @RequestBody OrderWrapper order
            );

    @PutMapping("/restaurant/ordercancel")
    public void orderCancel(
            @RequestBody List<CartItemInfoRequest> items
            );

    @GetMapping("/restaurant/isAdmin/{restaurantId}")
    public boolean isRestaurantAdmin(@PathVariable("restaurantId") UUID restaurantId);
}
