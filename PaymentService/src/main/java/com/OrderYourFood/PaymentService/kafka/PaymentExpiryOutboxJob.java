package com.OrderYourFood.PaymentService.kafka;

import com.OrderYourFood.PaymentService.entity.Payment;
import com.OrderYourFood.PaymentService.repository.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

@Component
public class PaymentExpiryOutboxJob {
    private static final Logger log = LoggerFactory.getLogger(
            PaymentExpiryOutboxJob.class
    );
    private final PaymentRepository repository;
    private final PaymentExpiryEventPublisher publisher;

    public PaymentExpiryOutboxJob(PaymentRepository repository, PaymentExpiryEventPublisher publisher) {
        this.repository = repository;
        this.publisher = publisher;
    }

    @Scheduled(fixedDelay = 5000L)
    public void publish(){
        List<Payment> eventsToTrigger = repository.findAllExpiryToTrigger(Instant.now());
        for(Payment e : eventsToTrigger){
            try{
                publisher.publish(e.getId());
            } catch (ExecutionException | TimeoutException | InterruptedException ex) {
                log.info("Event : \n{} \nfailed to publish {}", e.toString(), ex.getMessage());
            }
        }
    }
}
