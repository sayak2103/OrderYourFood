package com.OrderYourFood.OrderService.kafka;

import com.OrderYourFood.OrderService.dto.PaymentWrapper;
import com.OrderYourFood.OrderService.entity.PaymentStatus;
import com.OrderYourFood.OrderService.service.OrderService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PaymentEventListener {

    private final OrderService service;

    public PaymentEventListener(OrderService service) {
        this.service = service;
    }

    @KafkaListener(topics = "${kafka.topics.paymentTopic:payment}")
    public void onEvent(PaymentWrapper paymentWrapper){
        if(paymentWrapper.status()== PaymentStatus.SUCCESSFULL)
            service.paymentSuccess(paymentWrapper);
        else
            service.paymentFailed(paymentWrapper);
    }
}
