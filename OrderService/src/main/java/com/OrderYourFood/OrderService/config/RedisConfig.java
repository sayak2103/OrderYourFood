package com.OrderYourFood.OrderService.config;

import com.OrderYourFood.OrderService.dto.NotificationEventDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

@Configuration
public class RedisConfig {

    @Value("${spring.data.redis.host}")
    private String REDIS_HOST;
    @Value("${spring.data.redis.port}")
    private String REDIS_PORT;

    @Bean
    public ObjectMapper objectMapper(){
        ObjectMapper objectMapper = JsonMapper
                .builder()
                .findAndAddModules()
                .build();
        return objectMapper;
    }



    @Bean
    public RedisTemplate<String, NotificationEventDto> redisTemplate(
            RedisConnectionFactory redisConnectionFactory,
            ObjectMapper objectMapper
            ){
        RedisTemplate<String , NotificationEventDto> redisTemplate = new RedisTemplate<>();
        redisTemplate.setConnectionFactory(redisConnectionFactory);
        //
        StringRedisSerializer stringSerializer = new StringRedisSerializer();
        redisTemplate.setKeySerializer(stringSerializer);
        redisTemplate.setHashKeySerializer(stringSerializer);
        //
        JacksonJsonRedisSerializer jsonSerializer = new JacksonJsonRedisSerializer(
                objectMapper,
                NotificationEventDto.class
        );
        redisTemplate.setValueSerializer(jsonSerializer);
        redisTemplate.setHashValueSerializer(jsonSerializer);

        redisTemplate.afterPropertiesSet();
        return redisTemplate;
    }



}
