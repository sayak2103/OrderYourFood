package com.OrderYourFood.OrderService.repository;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

import java.util.UUID;

@FeignClient(name = "DELIVERY-SERVICE", path = "/internal/delivery")
public interface DeliveryConnection {

    @PutMapping("/order/{orderId}/cancel")
    void cancelDeliveryForOrder(@PathVariable("orderId") UUID orderId);
}
