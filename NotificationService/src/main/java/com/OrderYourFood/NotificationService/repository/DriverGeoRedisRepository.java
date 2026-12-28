package com.OrderYourFood.NotificationService.repository;

import com.OrderYourFood.NotificationService.dto.DriverLocationResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.geo.*;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class DriverGeoRedisRepository {

    private static final String DRIVER_GEO_KEY = "drivers:geo";
    private static final String DRIVER_HEARTBEAT_PREFIX = "driver:heartbeat:";
    private static final String CASCADE_STATE_PREFIX = "delivery:cascade:";
    private static final String CASCADE_EXPIRY_ZSET = "delivery:cascade:expiries";

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public DriverGeoRedisRepository(StringRedisTemplate redisTemplate, ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    public Optional<DriverLocationResponse> getDriverLocation(String driverId) {
        List<Point> positions = redisTemplate.opsForGeo().position(DRIVER_GEO_KEY, driverId);
        if (positions == null || positions.isEmpty() || positions.getFirst() == null) {
            return Optional.empty();
        }
        Point point = positions.getFirst();
        String lastPing = redisTemplate.opsForValue().get(DRIVER_HEARTBEAT_PREFIX + driverId);
        Instant updatedAt = (lastPing != null) ? Instant.parse(lastPing) : Instant.now();

        return Optional.of(new DriverLocationResponse(
                null,
                UUID.fromString(driverId),
                point.getY(), // Latitude
                point.getX(), // Longitude
                updatedAt
        ));
    }
}

