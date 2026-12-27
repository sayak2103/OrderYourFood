package com.OrderYourFood.CartService.repository;

import com.OrderYourFood.CartService.dto.CartItemInfoRequest;
import com.OrderYourFood.CartService.dto.CartItemInfoResponse;
import com.OrderYourFood.CartService.dto.RestaurantWrapper;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@FeignClient("RESTAURANT-SERVICE")
public interface RestaurantConnection {

    @PostMapping("/restaurant/cartitem/validate")
    public boolean validateCartItem(@RequestBody CartItemInfoRequest req);

    @PostMapping("/restaurant/cartitem")
    public List<CartItemInfoResponse> getCartItemInfo(@RequestBody List<CartItemInfoRequest> req);

    @PutMapping("/restaurant/checkout")
    public void updateInventoryOnOrder(@RequestBody List<CartItemInfoRequest> req);

    @PutMapping("/restaurant/ordercancel")
    public void updateInventoryOnCancel(@RequestBody List<CartItemInfoRequest> req);

    @GetMapping("/restaurant/info/{id}")
    public RestaurantWrapper getRestaurantInfo(@PathVariable("id") UUID id);

    @GetMapping("/restaurant/info/batch")
    public List<RestaurantWrapper> getBatchRestaurantInfo(@RequestBody List<UUID> ids);
}
