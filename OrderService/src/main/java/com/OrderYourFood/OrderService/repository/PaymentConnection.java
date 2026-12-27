package com.OrderYourFood.OrderService.repository;

import com.OrderYourFood.OrderService.dto.PaymentWrapper;
import com.OrderYourFood.OrderService.dto.RefundRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient("PAYMENT-SERVICE")
public interface PaymentConnection {

    @PostMapping("/payment/refund")
    public PaymentWrapper initiateRefund(@RequestBody RefundRequest req);
}
