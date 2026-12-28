package com.OrderYourFood.OrderService.controller;

import com.OrderYourFood.OrderService.dto.CartResponse;
import com.OrderYourFood.OrderService.dto.OrderWrapper;
import com.OrderYourFood.OrderService.dto.ValidateOtp;
import com.OrderYourFood.OrderService.security.AuthenticatedUser;
import com.OrderYourFood.OrderService.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

@RestController
@RequestMapping("/order")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/new")
    public OrderWrapper placeOrder(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @RequestBody CartResponse cart,
            @RequestHeader("Order-Idempotence-Key") UUID idempotenceKey
            ){
        return orderService.placeOrder(auth.id(), idempotenceKey, cart);
    }

    @GetMapping("/myorders/active")
    @PreAuthorize("hasRole('CUSTOMER')")
    public List<OrderWrapper> getMyActiveOrders(
            @AuthenticationPrincipal AuthenticatedUser auth
    ) {
        return orderService.getMyActiveOrders(auth.id());
    }

    @GetMapping("/myorders/restaurant/{restaurantId}")
    @PreAuthorize("hasRole('RESTAURANT_ADMIN')")
    public List<OrderWrapper> getRestaurantOrders(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @PathVariable("restaurantId") UUID restaurantId
    ){
        return orderService.getAllRestaurantOrder(auth.id(), restaurantId);
    }


    @GetMapping("/myorders/{orderId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public OrderWrapper getOrderInfo(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable("orderId") UUID orderId
    ){
        return orderService.getOrderInfo(user.id(), orderId);
    }

    @GetMapping("/myorders")
    @PreAuthorize("hasRole('CUSTOMER')")
    public List<OrderWrapper> getMyOrders(
            @AuthenticationPrincipal AuthenticatedUser auth
    ){
        return orderService.getOrderHistory(auth.id());
    }


    @PutMapping("/restaurantaccepted/{orderId}")
    public OrderWrapper restaurantAccepted(
            @PathVariable("orderId") UUID orderId,
            @RequestBody long durationMinutes
    ) throws ExecutionException, InterruptedException, TimeoutException {
        return orderService.restaurantAccepted(orderId, durationMinutes);
    }

    @PutMapping("/restaurantrejected/{orderId}")
    public OrderWrapper restaurantRejected(@PathVariable("orderId") UUID orderId, @RequestBody String msg){
        return orderService.restaurantRejected(orderId, msg);
    }

    @PutMapping("/restaurantcomplete/{orderId}")
    public OrderWrapper restaurantCompleted(@PathVariable("orderId") UUID orderId){
        return orderService.restaurantComplete(orderId);
    }

    @PutMapping("/cancel/{orderId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public OrderWrapper cancelOrder(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @PathVariable("orderId") UUID orderId
    ){
        return orderService.cancelOrder(auth.id(), orderId);
    }

    @PutMapping("/{orderId}/delivery-assigned/{deliveryId}")
    ResponseEntity<?> assignDelivery(
            @PathVariable("orderId") UUID orderId,
            @PathVariable("deliveryId") UUID deliveryId
    ){
        OrderWrapper order = orderService.assignDelivery(orderId, deliveryId);
        return ResponseEntity.ok(order);
    }

    @PutMapping("/order-picked/{orderId}")
    public OrderWrapper orderPickedUp(
            @PathVariable("orderId") UUID orderId,
            @RequestParam("deliveryDurationSeconds") long deliveryDurationSeconds
    ){
        return orderService.orderPickedUp(orderId, Duration.ofSeconds(deliveryDurationSeconds));
    }

    @PutMapping("/delivered/{orderId}")
    public OrderWrapper orderDelivered(
            @PathVariable("orderId") UUID orderId,
            @RequestBody ValidateOtp otpDto
    ){
        return orderService.orderDelivered(orderId, otpDto.otp());
    }

}
