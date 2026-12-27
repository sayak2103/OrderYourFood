package com.OrderYourFood.PaymentService.kafka;

import com.OrderYourFood.PaymentService.dto.PaymentWrapper;
import com.OrderYourFood.PaymentService.entity.Payment;
import com.OrderYourFood.PaymentService.exception.ResourceNotFoundException;
import com.OrderYourFood.PaymentService.repository.PaymentRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Service
public class PaymentExpiryEventPublisher {

    @Value("${kafka.topics.paymentExpiryTopic:paymentExpiry}")
    private String paymentExpirytopic;

    public final KafkaTemplate<String, PaymentWrapper> kafka;
    public final PaymentRepository eventRepository;

    public PaymentExpiryEventPublisher(KafkaTemplate<String, PaymentWrapper> kafka, PaymentRepository repository) {
        this.kafka = kafka;
        this.eventRepository = repository;
    }

    @Transactional
    public void publish(UUID id) throws ExecutionException, InterruptedException, TimeoutException {
        Payment event = eventRepository.lockById(id)
                .orElseThrow(
                        ()->(new ResourceNotFoundException("Event Not found to publish"))
                );
        if(event.getExpiryPublishedAt()!=null)
            return;
        kafka.send(paymentExpirytopic,event.getId().toString(), PaymentWrapper.from(event))
                .get(12, TimeUnit.SECONDS);
        event.setExpiryPublishedAt(Instant.now());
    }
}
