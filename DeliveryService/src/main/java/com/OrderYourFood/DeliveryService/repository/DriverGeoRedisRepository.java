package com.OrderYourFood.DeliveryService.repository;

import com.OrderYourFood.DeliveryService.dto.DriverCascadeState;
import com.OrderYourFood.DeliveryService.dto.DriverLocationResponse;
import com.OrderYourFood.DeliveryService.dto.LocationPingRequest;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.geo.*;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.GeoOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.time.Duration;
import java.time.Instant;
import java.util.*;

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


    public void updateDriverLocation(UUID driverId, LocationPingRequest loc) {
        GeoOperations<String, String> geoOps = redisTemplate.opsForGeo();
        geoOps.add(DRIVER_GEO_KEY, new Point(loc.longitude(), loc.latitude()), driverId.toString());
        // Refresh 15-second heartbeat TTL (pings arrive every 2 seconds)
        redisTemplate.opsForValue().set(
                DRIVER_HEARTBEAT_PREFIX + driverId,
                Instant.now().toString(),
                Duration.ofSeconds(15)
        );
    }

    public void removeDriverFromGeo(UUID driverId) {
        redisTemplate.opsForGeo().remove(DRIVER_GEO_KEY, driverId.toString());
        redisTemplate.delete(DRIVER_HEARTBEAT_PREFIX + driverId);
    }

    public boolean isDriverHeartbeatAlive(UUID driverId) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(DRIVER_HEARTBEAT_PREFIX + driverId));
    }

    public Optional<DriverLocationResponse> getDriverLocation(UUID orderId, UUID driverId) {
        List<Point> positions = redisTemplate.opsForGeo().position(DRIVER_GEO_KEY, driverId.toString());
        if (positions == null || positions.isEmpty() || positions.getFirst() == null) {
            return Optional.empty();
        }
        Point point = positions.getFirst();
        String lastPing = redisTemplate.opsForValue().get(DRIVER_HEARTBEAT_PREFIX + driverId);
        Instant updatedAt = (lastPing != null) ? Instant.parse(lastPing) : Instant.now();

        return Optional.of(new DriverLocationResponse(
                orderId,
                driverId,
                point.getY(), // Latitude
                point.getX(), // Longitude
                updatedAt
        ));
    }

    // Find up to N nearest drivers within radiusKm, sorted closest-first
    public List<GeoResult<RedisGeoCommands.GeoLocation<String>>> findNearestDrivers(
            double pickupLat, double pickupLng, double radiusKm, int limit) {
        Circle searchArea = new Circle(new Point(pickupLng, pickupLat), new Distance(radiusKm, Metrics.KILOMETERS));
        RedisGeoCommands.GeoRadiusCommandArgs args = RedisGeoCommands.GeoRadiusCommandArgs
                .newGeoRadiusArgs()
                .includeDistance()
                .includeCoordinates()
                .sortAscending()
                .limit(limit);

        GeoResults<RedisGeoCommands.GeoLocation<String>> results =
                redisTemplate.opsForGeo().radius(DRIVER_GEO_KEY, searchArea, args);

        return results != null ? results.getContent() : List.of();
    }

    // --- 2. Top-10 Cascade State Management ---

    public void saveCascadeState(DriverCascadeState state) {
        try {
            String json = objectMapper.writeValueAsString(state);
            String key = CASCADE_STATE_PREFIX + state.orderId();
            redisTemplate.opsForValue().set(key, json, Duration.ofMinutes(10));
            redisTemplate.opsForZSet().add(
                    CASCADE_EXPIRY_ZSET,
                    state.orderId().toString(),
                    state.currentOfferExpiresAt().toEpochMilli()
            );
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize DriverCascadeState", e);
        }
    }

    public Optional<DriverCascadeState> getCascadeState(UUID orderId) {
        String json = redisTemplate.opsForValue().get(CASCADE_STATE_PREFIX + orderId);
        if (json == null) return Optional.empty();
        try {
            return Optional.of(objectMapper.readValue(json, DriverCascadeState.class));
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to deserialize DriverCascadeState", e);
        }
    }

    public void clearCascadeState(UUID orderId) {
        redisTemplate.delete(CASCADE_STATE_PREFIX + orderId);
        redisTemplate.opsForZSet().remove(CASCADE_EXPIRY_ZSET, orderId.toString());
    }

    // Fetch all orderIds whose current 10-second driver offer has expired
    public Set<String> findExpiredCascadeOrderIds(Instant now) {
        Set<String> expired = redisTemplate.opsForZSet()
                .rangeByScore(CASCADE_EXPIRY_ZSET, 0, now.toEpochMilli());
        return expired != null ? expired : Set.of();
    }
}

