package com.OrderYourFood.OrderService.repository;


import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

@FeignClient("NOTIFICATION-SERVICE")
public interface NotificationConnection {

    @PutMapping(value = "/notification/stop/delivery/{orderId}")
    public ResponseEntity<?> stopDriverLocation(
            @PathVariable("orderId") String orderId
    );
}
