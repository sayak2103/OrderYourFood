package com.OrderYourFood.OrderService.kafka;

import com.OrderYourFood.OrderService.dto.PaymentWrapper;
import com.OrderYourFood.OrderService.service.OrderService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PaymentExpiryEventListener {

    private final OrderService service;

    public PaymentExpiryEventListener(OrderService service) {
        this.service = service;
    }

    @KafkaListener(topics = "${kafka.topics.paymentExpiryTopic:paymentExpiry}")
    public void onEvent(PaymentWrapper paymentWrapper){
        service.paymentTimeOut(paymentWrapper);
    }
}
