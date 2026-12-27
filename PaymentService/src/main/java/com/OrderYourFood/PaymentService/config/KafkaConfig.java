package com.OrderYourFood.PaymentService.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
public class KafkaConfig {

    @Value("${kafka.topics.paymentExpiryTopic:paymentExpiry}")
    private String paymentExpirytopic;

    @Value("${kafka.topics.paymentTopic:payment}")
    private String paymentTopic;

    @Bean
    NewTopic payment(){
        return TopicBuilder.name(paymentTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    NewTopic paymentExpiry(){
        return TopicBuilder.name(paymentExpirytopic)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    DefaultErrorHandler kafkaErrorHandler(){
        return new DefaultErrorHandler(
                new FixedBackOff(2000L, 5)
        );
    }



}
