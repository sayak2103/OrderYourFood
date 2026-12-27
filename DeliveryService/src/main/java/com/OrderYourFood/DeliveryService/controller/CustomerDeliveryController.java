package com.OrderYourFood.DeliveryService.controller;

import com.OrderYourFood.DeliveryService.dto.DeliveryWrapper;
import com.OrderYourFood.DeliveryService.dto.DriverLocationResponse;
import com.OrderYourFood.DeliveryService.security.AuthenticatedUser;
import com.OrderYourFood.DeliveryService.service.DeliveryService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/delivery/customer")
@PreAuthorize("hasRole('CUSTOMER')")
public class CustomerDeliveryController {

    private final DeliveryService deliveryService;

    public CustomerDeliveryController(DeliveryService deliveryService) {
        this.deliveryService = deliveryService;
    }

    // 1. Get delivery details, status, and 4-digit OTP for Customer Order Tracking screen
    @GetMapping("/order/{orderId}")
    public ResponseEntity<DeliveryWrapper> getDeliveryDetails(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orderId) {
        return ResponseEntity.ok(
                deliveryService.getDeliveryByOrderIdForCustomer(user.id(), orderId)
        );
    }

    // 2. Get live driver GPS coordinates from Redis GEO for the live map pin
    @GetMapping("/order/{orderId}/driver-location")
    public ResponseEntity<DriverLocationResponse> getLiveDriverLocation(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orderId) {
        return ResponseEntity.ok(
                deliveryService.getLiveDriverLocationForOrder(user.id(), orderId)
        );
    }
}
