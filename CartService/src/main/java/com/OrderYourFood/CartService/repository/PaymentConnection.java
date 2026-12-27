package com.OrderYourFood.CartService.repository;

import com.OrderYourFood.CartService.dto.PaymentRequest;
import com.OrderYourFood.CartService.dto.PaymentWrapper;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Optional;
import java.util.UUID;

@FeignClient("PAYMENT-SERVICE")
public interface PaymentConnection {

    @PostMapping("/payment/new")
    public PaymentWrapper initiatePayment(@RequestBody PaymentRequest req);

    @GetMapping("/payment/repeat")
    Optional<PaymentWrapper> getByIdempotencyKey(@RequestParam("IKey") UUID idempotencyKey);
}
