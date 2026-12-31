package com.OrderYourFood.RestaurantService.controller;

import com.OrderYourFood.RestaurantService.dto.OrderWrapper;
import com.OrderYourFood.RestaurantService.dto.RestaurantOrderWrapper;
import com.OrderYourFood.RestaurantService.dto.VerifyOtpRequest;
import com.OrderYourFood.RestaurantService.repository.DeliveryConnection;
import com.OrderYourFood.RestaurantService.security.AuthenticatedUser;
import com.OrderYourFood.RestaurantService.service.RestaurantOrderService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/restaurant/order")
public class RestaurantOrderController {
    private final RestaurantOrderService service;

    public RestaurantOrderController(RestaurantOrderService service, DeliveryConnection deliveryConnection) {
        this.service = service;
    }

    @PostMapping("/new")
    public ResponseEntity<RestaurantOrderWrapper> createNewOrder(
            @RequestHeader("Restaurant-Idempotence-Key") UUID idempotenceKey,
            @RequestBody OrderWrapper order) {
        RestaurantOrderWrapper orderWrapper = service.createOrder(order, idempotenceKey, order.userId());
        return ResponseEntity.ok(orderWrapper);
    }

    @GetMapping("/{restaurantId}/pending")
    @PreAuthorize("hasRole('RESTAURANT_ADMIN')")
    public ResponseEntity<List<RestaurantOrderWrapper>> getPendingOrders(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @PathVariable UUID restaurantId) {
        return ResponseEntity.ok(service.getRestaurantPendingOrders(auth.id(), restaurantId));
    }

    @GetMapping("/{restaurantId}/active")
    @PreAuthorize("hasRole('RESTAURANT_ADMIN')")
    public ResponseEntity<List<RestaurantOrderWrapper>> getActiveOrders(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @PathVariable UUID restaurantId) {
        return ResponseEntity.ok(service.getRestaurantActiveOrders(auth.id(), restaurantId));
    }

    @GetMapping("/{restaurantId}/all")
    @PreAuthorize("hasRole('RESTAURANT_ADMIN')")
    public ResponseEntity<Page<RestaurantOrderWrapper>> getAttOrders(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @PathVariable UUID restaurantId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(service.getRestaurantAllOrders(auth.id(), restaurantId, page, size));
    }


    @PutMapping("/{orderId}/accept")
    @PreAuthorize("hasRole('RESTAURANT_ADMIN')")
    public ResponseEntity<?> acceptOrder(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @PathVariable UUID orderId,
            @RequestParam long durationMinutes) {
        service.acceptOrder(auth.id(), orderId, durationMinutes);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{orderId}/reject")
    @PreAuthorize("hasRole('RESTAURANT_ADMIN')")
    public ResponseEntity<?> rejectOrder(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @PathVariable UUID orderId,
            @RequestParam(defaultValue = "Rejected by restaurant") String reason) {
        service.rejectOrder(auth.id(), orderId, reason);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{orderId}/prepared")
    @PreAuthorize("hasRole('RESTAURANT_ADMIN')")
    public ResponseEntity<?> markOrderPrepared(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @PathVariable UUID orderId) {
        service.orderPrepared(auth.id(), orderId);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{orderId}/pick-up")
    @PreAuthorize("hasRole('RESTAURANT_ADMIN')")
    public ResponseEntity<?> checkOrderPickup(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @PathVariable UUID orderId,
            @RequestBody VerifyOtpRequest req
            ){
        return ResponseEntity.ok(
                service.checkOrderPickup(auth.id(), orderId, req)
        );
    }
}
