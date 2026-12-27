package com.OrderYourFood.DeliveryService.controller;

import com.OrderYourFood.DeliveryService.dto.DeliverySearchRequest;
import com.OrderYourFood.DeliveryService.service.DeliveryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/internal/delivery")
public class InternalDeliveryController {

    private final DeliveryService deliveryService;

    public InternalDeliveryController(DeliveryService deliveryService) {
        this.deliveryService = deliveryService;
    }

    @PostMapping("/dispatch")
    public ResponseEntity<?> triggerDriverDispatch(@RequestBody DeliverySearchRequest event) {
        deliveryService.initiateDriverSearch(event);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/order/{orderId}/cancel")
    public ResponseEntity<?> cancelDeliveryForOrder(@PathVariable("orderId") UUID orderId) {
        deliveryService.cancelDeliveryByOrderId(orderId);
        return ResponseEntity.ok().build();
    }

}
