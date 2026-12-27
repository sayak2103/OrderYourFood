package com.OrderYourFood.NotificationService.config;

import com.OrderYourFood.NotificationService.dto.NotificationEventDto;
import com.OrderYourFood.NotificationService.service.NotificationSubscriber;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.data.redis.listener.adapter.MessageListenerAdapter;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;
import tools.jackson.databind.ObjectMapper;

@Configuration
public class RedisConsumerConfig {
    @Value("${spring.data.redis.notification_key}")
    private String REDIS_NOTIFICATION_KEY;

    @Bean
    public MessageListenerAdapter listenerAdapter(NotificationSubscriber subscriber) {
        ObjectMapper mapper = new ObjectMapper();

        JacksonJsonRedisSerializer serializer = new JacksonJsonRedisSerializer(
                mapper ,NotificationEventDto.class
        );

        MessageListenerAdapter adapter = new MessageListenerAdapter(subscriber, "onMessage");
        adapter.setSerializer(serializer);
        return adapter;
    }

    @Bean
    public RedisMessageListenerContainer redisContainer(
            RedisConnectionFactory connectionFactory,
            MessageListenerAdapter listenerAdapter) {

        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        container.addMessageListener(listenerAdapter, new ChannelTopic(REDIS_NOTIFICATION_KEY));
        return container;
    }
}