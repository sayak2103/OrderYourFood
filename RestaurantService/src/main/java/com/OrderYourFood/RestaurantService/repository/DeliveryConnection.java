package com.OrderYourFood.RestaurantService.repository;

import com.OrderYourFood.RestaurantService.dto.VerifyOtpRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.UUID;

@FeignClient("DELIVERY-SERVICE")
public interface DeliveryConnection {

    @PutMapping("/delivery/restaurant/order-pickup/{orderId}")
    public ResponseEntity<?> checkOrderPickup(
            @PathVariable UUID orderId,
            @RequestBody VerifyOtpRequest req
    );
}
