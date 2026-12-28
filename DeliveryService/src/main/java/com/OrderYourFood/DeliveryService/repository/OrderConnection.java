package com.OrderYourFood.DeliveryService.repository;

import com.OrderYourFood.DeliveryService.dto.OrderWrapper;
import com.OrderYourFood.DeliveryService.dto.VerifyOtpRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.UUID;

@FeignClient(name = "ORDER-SERVICE", path = "/order")
public interface OrderConnection {

    @PutMapping("/{orderId}/delivery-assigned/{deliveryId}")
    OrderWrapper assignDelivery(
            @PathVariable("orderId") UUID orderId,
            @PathVariable("deliveryId") UUID deliveryId
    );

    @PutMapping("/order-picked/{orderId}")
    void markOrderPickedUp(
            @PathVariable("orderId") UUID orderId,
            @RequestParam("deliveryDurationSeconds") long deliveryDurationSeconds
    );

    @PutMapping("/delivered/{orderId}")
    void markOrderDelivered(@PathVariable("orderId") UUID orderId,
                            @RequestBody VerifyOtpRequest otpDto
                            );
}

