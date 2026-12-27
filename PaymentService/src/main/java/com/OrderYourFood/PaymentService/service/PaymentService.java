package com.OrderYourFood.PaymentService.service;

import com.OrderYourFood.PaymentService.dto.PaymentRequest;
import com.OrderYourFood.PaymentService.dto.PaymentWrapper;
import com.OrderYourFood.PaymentService.dto.RefundRequest;
import com.OrderYourFood.PaymentService.entity.Payment;
import com.OrderYourFood.PaymentService.entity.PaymentStatus;
import com.OrderYourFood.PaymentService.entity.Refund;
import com.OrderYourFood.PaymentService.exception.InvalidArgumentException;
import com.OrderYourFood.PaymentService.exception.ResourceNotFoundException;
import com.OrderYourFood.PaymentService.repository.PaymentRepository;
import com.OrderYourFood.PaymentService.repository.RefundRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Service
public class PaymentService {
    private final PaymentRepository paymentRepository;
    private final RefundRepository refundRepository;

    @Value("${kafka.topics.paymentExpiryTopic.triggerDeltaSeconds:20}")
    private long expiryTimeDelta;

    @Value("${payment.mock.successRate:0.85}")
    private double mockSuccessRate;

    public PaymentService(PaymentRepository paymentRepository, RefundRepository refundRepository) {
        this.paymentRepository = paymentRepository;
        this.refundRepository = refundRepository;
    }

    @Transactional
    public PaymentWrapper initiatePayment(PaymentRequest req){
        Payment repeatPayment = paymentRepository.findByIdempotenceKey(req.idempotenceKey())
                .orElse(null);
        if(repeatPayment!=null)
            return PaymentWrapper.from(repeatPayment);
        //
        long paymentCompleteDeltaSeconds = (long)((Math.random()*2)*expiryTimeDelta);
        PaymentStatus status = (Math.random() <= mockSuccessRate)? PaymentStatus.SUCCESSFULL : PaymentStatus.FAILED;
        Payment payment = new Payment(
                req.userId(), req.orderIds(), req.idempotenceKey(),req.amount(),
                status, paymentCompleteDeltaSeconds, expiryTimeDelta
        );
        paymentRepository.save(payment);
        return PaymentWrapper.from(payment);
    }

    @Transactional
    public PaymentWrapper initiateRefund(RefundRequest req){
        Refund repeatRefund = refundRepository.findByIdempotenceKey(req.idempotenceKey())
                .orElse(null);
        if(repeatRefund!=null)
            return PaymentWrapper.from(repeatRefund);
        //
        Refund refund = new Refund(
                req.userId(), req.orderIds(), req.idempotenceKey(), req.amount()
        );
        refundRepository.save(refund);
        return PaymentWrapper.from(refund);
    }

    public Optional<PaymentWrapper> findByIdempotenceKey(UUID idempotencyKey) {
        Payment payment = paymentRepository.findByIdempotenceKey(idempotencyKey)
                .orElse(null);
        if(payment==null)
            return Optional.empty();
        else
            return Optional.of(PaymentWrapper.from(payment));
    }


    public PaymentWrapper getPaymentByIdForUser(UUID userId, UUID paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));
        if (!Objects.equals(payment.getUserId(), userId)) {
            throw new InvalidArgumentException("Unauthorized access to payment");
        }
        return PaymentWrapper.from(payment);
    }

    public List<PaymentWrapper> getUserPaymentHistory(UUID userId) {
        return paymentRepository.findAllByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(PaymentWrapper::from)
                .toList();
    }
}
