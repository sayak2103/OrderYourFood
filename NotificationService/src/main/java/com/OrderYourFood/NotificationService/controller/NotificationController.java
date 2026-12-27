package com.OrderYourFood.NotificationService.controller;

import com.OrderYourFood.NotificationService.security.AuthenticatedUser;
import com.OrderYourFood.NotificationService.service.SseEmitterService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.UUID;

@RestController
@RequestMapping("/notification")
public class NotificationController {

    private final SseEmitterService sseEmitterService;

    public NotificationController(SseEmitterService sseEmitterService) {
        this.sseEmitterService = sseEmitterService;
    }

    // Customer & Delivery Partner stream (keyed by userId / driverId)
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamNotifications(
            @AuthenticationPrincipal AuthenticatedUser auth,
            HttpServletResponse response) {
        response.setHeader("X-Accel-Buffering", "no");
        response.setHeader("Cache-Control", "no-cache");
        return sseEmitterService.createEmitter(auth.id().toString());
    }

    // Restaurant Partner Dashboard stream (keyed by restaurantId)
    @GetMapping(value = "/stream/restaurant/{restaurantId}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @PreAuthorize("hasRole('RESTAURANT_ADMIN')")
    public SseEmitter streamRestaurantNotifications(
            @PathVariable UUID restaurantId,
            HttpServletResponse response) {
        response.setHeader("X-Accel-Buffering", "no");
        response.setHeader("Cache-Control", "no-cache");
        return sseEmitterService.createEmitter(restaurantId.toString());
    }
}
