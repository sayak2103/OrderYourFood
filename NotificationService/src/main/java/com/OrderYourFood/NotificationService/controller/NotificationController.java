package com.OrderYourFood.NotificationService.controller;

import com.OrderYourFood.NotificationService.security.AuthenticatedUser;
import com.OrderYourFood.NotificationService.service.DriverLiveLocaionUpdate;
import com.OrderYourFood.NotificationService.service.RestaurantConnection;
import com.OrderYourFood.NotificationService.service.SseEmitterService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.ws.rs.Path;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.UUID;

@RestController
@RequestMapping("/notification")
public class NotificationController {

    private final SseEmitterService sseEmitterService;
    private final DriverLiveLocaionUpdate driverLiveLocaionUpdate;
    private final RestaurantConnection restaurantConnection;

    public NotificationController(SseEmitterService sseEmitterService, DriverLiveLocaionUpdate driverLiveLocaionUpdate, RestaurantConnection restaurantConnection) {
        this.sseEmitterService = sseEmitterService;
        this.driverLiveLocaionUpdate = driverLiveLocaionUpdate;
        this.restaurantConnection = restaurantConnection;
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamNotifications(
            @AuthenticationPrincipal AuthenticatedUser auth,
            HttpServletResponse response) {
        response.setHeader("X-Accel-Buffering", "no");
        response.setHeader("Cache-Control", "no-cache");
        return sseEmitterService.createEmitter(auth.id().toString());
    }

    @GetMapping(value = "/stream/delivery/{orderId}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamDriverLocation(
            @PathVariable("orderId") String orderId,
            @AuthenticationPrincipal AuthenticatedUser user,
            HttpServletResponse response
    ){
        response.setHeader("X-Accel-Buffering", "no");
        response.setHeader("Cache-Control", "no-cache");
        return driverLiveLocaionUpdate.subscribeForLocation(user.id().toString(), orderId);
    }

    @PutMapping(value = "/stop/delivery/{orderId}")
    public ResponseEntity<?> stopDriverLocation(
            @PathVariable("orderId") String orderId,
            @AuthenticationPrincipal AuthenticatedUser user
    ){
        driverLiveLocaionUpdate.unSubscribeForLocation(user.id().toString(), orderId);
        return ResponseEntity.ok().build();
    }

    @GetMapping(value = "/stream/restaurant/{restaurantId}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @PreAuthorize("hasRole('RESTAURANT_ADMIN')")
    public SseEmitter streamRestaurantNotifications(
            @PathVariable UUID restaurantId,
            HttpServletResponse response) {
        if(!restaurantConnection.isRestuarantAdmin(restaurantId))
            throw new RuntimeException("You are not a admin for this restaurant");
        response.setHeader("X-Accel-Buffering", "no");
        response.setHeader("Cache-Control", "no-cache");
        return sseEmitterService.createEmitter(restaurantId.toString());
    }
}
