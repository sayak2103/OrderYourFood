package com.OrderYourFood.NotificationService.repository;

import com.OrderYourFood.NotificationService.dto.DeliveryWrapper;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

@FeignClient("DELIVERY-SERVICE")
public interface DeliveryConnection {

    @GetMapping("/delivery/customer/order/{orderId}")
    public DeliveryWrapper getDeliveryDetails(
            @PathVariable UUID orderId);
}
