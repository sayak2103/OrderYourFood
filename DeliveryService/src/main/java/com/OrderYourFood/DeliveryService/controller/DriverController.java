package com.OrderYourFood.DeliveryService.controller;

import com.OrderYourFood.DeliveryService.dto.DeliveryWrapper;
import com.OrderYourFood.DeliveryService.dto.LocationPingRequest;
import com.OrderYourFood.DeliveryService.dto.VerifyOtpRequest;
import com.OrderYourFood.DeliveryService.entity.DeliveryPartner;
import com.OrderYourFood.DeliveryService.security.AuthenticatedUser;
import com.OrderYourFood.DeliveryService.service.DeliveryService;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/delivery/driver")
@PreAuthorize("hasRole('DELIVERY_PARTNER')")
public class DriverController {

    private final DeliveryService deliveryService;

    public DriverController(DeliveryService deliveryService) {
        this.deliveryService = deliveryService;
    }

    // 1. Initialize or fetch driver profile on first app open
    @PostMapping("/profile/init")
    public ResponseEntity<DeliveryPartner> initDriverProfile(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestParam String name,
            @RequestParam(required = false, defaultValue = "") String phoneNumber) {
        return ResponseEntity.ok(
                deliveryService.registerOrGetDriver(user.id(), name, phoneNumber)
        );
    }

    // 2. Toggle Online / Offline status (requires initial lat/lng when going online)
    @PutMapping("/status")
    public ResponseEntity<Map<String, Object>> toggleOnlineStatus(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestParam boolean isOnline,
            @RequestParam(required = false) Double lat,
            @RequestParam(required = false) Double lng) {
        boolean currentStatus = deliveryService.toggleDriverOnlineStatus(user.id(), isOnline, lat, lng);
        return ResponseEntity.ok(Map.of(
                "driverId", user.id(),
                "isOnline", currentStatus
        ));
    }

    // 3. High-frequency GPS ingestion (called every 2 seconds by Driver Frontend)
    @PostMapping("/location")
    public ResponseEntity<Void> updateLiveLocation(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestBody LocationPingRequest request) {
        deliveryService.updateDriverLiveLocation(user.id(), request);
        return ResponseEntity.ok().build();
    }

    // 4. Accept incoming 10-second delivery offer popup
    @PostMapping("/offers/{orderId}/accept")
    public ResponseEntity<DeliveryWrapper> acceptOffer(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orderId) {
        return ResponseEntity.ok(
                deliveryService.acceptDeliveryOffer(user.id(), orderId)
        );
    }

    // 5. Reject incoming 10-second delivery offer popup
    @PostMapping("/offers/{orderId}/reject")
    public ResponseEntity<Void> rejectOffer(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID orderId) {
        deliveryService.rejectDeliveryOffer(user.id(), orderId);
        return ResponseEntity.ok().build();
    }

    // 6. Mark arrived at restaurant
    @PutMapping("/{deliveryId}/arrived")
    public ResponseEntity<DeliveryWrapper> markArrivedAtRestaurant(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID deliveryId) {
        return ResponseEntity.ok(
                deliveryService.markArrivedAtRestaurant(user.id(), deliveryId)
        );
    }

    // 7. Confirm food picked up from restaurant (-> updates OrderService to OUT_FOR_DELIVERY)
    @PutMapping("/{deliveryId}/picked-up")
    public ResponseEntity<DeliveryWrapper> confirmPickedUp(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID deliveryId,
            @RequestBody VerifyOtpRequest otpDto
            ) {
        return ResponseEntity.ok(
                deliveryService.confirmOrderPickedUp(user.id(), deliveryId, otpDto.otp())
        );
    }

    // 8. Confirm order delivered using customer's 4-digit OTP (-> updates OrderService to DELIVERED)
    @PutMapping("/{deliveryId}/deliver")
    public ResponseEntity<DeliveryWrapper> confirmDelivered(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID deliveryId,
            @RequestBody VerifyOtpRequest request) {
        return ResponseEntity.ok(
                deliveryService.confirmOrderDelivered(user.id(), deliveryId, request.otp())
        );
    }

    // 9. Get active delivery task (used when driver opens/refreshes the app)
    @GetMapping("/active")
    public ResponseEntity<DeliveryWrapper> getActiveDelivery(
            @AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(
                deliveryService.getDriverActiveDelivery(user.id())
        );
    }

    // 10. Paginated past deliveries for Driver Dashboard
    @GetMapping("/history")
    public ResponseEntity<Page<DeliveryWrapper>> getDeliveryHistory(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(
                deliveryService.getDriverDeliveryHistory(user.id(), page, size)
        );
    }

    // 11. Driver earnings summary for a date range (YYYY-MM-DD)
    @GetMapping("/earnings")
    public ResponseEntity<Map<String, Object>> getDriverEarnings(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        Instant start = from.atStartOfDay().toInstant(ZoneOffset.UTC);
        Instant end = to.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC);
        double totalEarnings = deliveryService.getDriverEarnings(user.id(), start, end);
        return ResponseEntity.ok(Map.of(
                "driverId", user.id(),
                "from", from,
                "to", to,
                "totalEarnings", totalEarnings
        ));
    }
}
