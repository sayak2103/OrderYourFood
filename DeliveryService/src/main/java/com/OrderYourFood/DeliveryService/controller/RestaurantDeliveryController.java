package com.OrderYourFood.DeliveryService.controller;

import com.OrderYourFood.DeliveryService.dto.DeliveryWrapper;
import com.OrderYourFood.DeliveryService.dto.DriverLocationResponse;
import com.OrderYourFood.DeliveryService.dto.VerifyOtpRequest;
import com.OrderYourFood.DeliveryService.security.AuthenticatedUser;
import com.OrderYourFood.DeliveryService.service.DeliveryService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/delivery/restaurant")
@PreAuthorize("hasRole('RESTAURANT_ADMIN')")
public class RestaurantDeliveryController {

    private final DeliveryService deliveryService;

    public RestaurantDeliveryController(DeliveryService deliveryService) {
        this.deliveryService = deliveryService;
    }

    @PutMapping("/order-pickup/{orderId}")
    public ResponseEntity<?> checkDeliveryPickup(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orderId,
            @RequestBody VerifyOtpRequest req
            ) {
        return ResponseEntity.ok(
                deliveryService.confirmOrderPickedUp(orderId, req.otp())
        );
    }
}
