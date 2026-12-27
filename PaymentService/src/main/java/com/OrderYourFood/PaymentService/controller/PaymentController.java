package com.OrderYourFood.PaymentService.controller;

import com.OrderYourFood.PaymentService.dto.PaymentRequest;
import com.OrderYourFood.PaymentService.dto.PaymentWrapper;
import com.OrderYourFood.PaymentService.dto.RefundRequest;
import com.OrderYourFood.PaymentService.security.AuthenticatedUser;
import com.OrderYourFood.PaymentService.service.PaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/payment")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/new")
    public PaymentWrapper initiatePayment(@RequestBody PaymentRequest request) {
        return paymentService.initiatePayment(request);
    }

    @PostMapping("/refund")
    public PaymentWrapper initiateRefund(@RequestBody RefundRequest req) {
        return paymentService.initiateRefund(req);
    }

    @GetMapping("/repeat")
    public Optional<PaymentWrapper> getByIdempotencyKey(@RequestParam("IKey") UUID idempotencyKey) {
        return paymentService.findByIdempotenceKey(idempotencyKey);
    }

    @GetMapping("/{paymentId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<?> getPaymentStatus(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @PathVariable UUID paymentId) {
        return ResponseEntity.ok(paymentService.getPaymentByIdForUser(auth.id(), paymentId));
    }

    @GetMapping("/history")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<?> getUserPayments(
            @AuthenticationPrincipal AuthenticatedUser auth) {
        return ResponseEntity.ok(paymentService.getUserPaymentHistory(auth.id()));
    }
}

