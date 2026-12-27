package com.OrderYourFood.RestaurantService.repository;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.UUID;

@FeignClient("ORDER-SERVICE")
public interface OrderConnection {

    @PutMapping("/order/restaurantaccepted/{orderId}")
    public void restaurantAccepted(
            @PathVariable("orderId") UUID orderID,
            @RequestBody long durationMinutes
    );

    @PutMapping("/order/restaurantrejected/{orderId}")
    public void restaurantRejected(
            @PathVariable("orderId") UUID orderID,
            @RequestBody String msg
    );

    @PutMapping("/order/restaurantcomplete/{orderId}")
    void restaurantCompleted(
            @PathVariable("orderId") UUID orderId
    );
}
