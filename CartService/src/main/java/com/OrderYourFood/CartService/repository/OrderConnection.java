package com.OrderYourFood.CartService.repository;

import com.OrderYourFood.CartService.dto.CartResponse;
import com.OrderYourFood.CartService.dto.OrderWrapper;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.UUID;

@FeignClient("ORDER-SERVICE")
public interface OrderConnection {

    @PostMapping("/order/new")
    public OrderWrapper placeOrder(
            @RequestBody CartResponse cart,
            @RequestHeader("Order-Idempotence-Key") UUID idempotenceKey);
}
