package com.OrderYourFood.OrderService.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
public class KafkaConfig {

    @Value("${kafka.topics.deliverySearch:DeliverySearch}")
    private String deliverySearchTopic;

    @Bean
    NewTopic deliverySearchTopic(){
        return TopicBuilder.name(deliverySearchTopic)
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
