package com.OrderYourFood.DeliveryService.redis;

import com.OrderYourFood.DeliveryService.repository.DriverGeoRedisRepository;
import com.OrderYourFood.DeliveryService.service.DeliveryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@Component
public class CascadeOfferTimeoutJob {

    private static final Logger log = LoggerFactory.getLogger(CascadeOfferTimeoutJob.class);
    private final DriverGeoRedisRepository geoRedisRepository;
    private final DeliveryService deliveryService;

    public CascadeOfferTimeoutJob(DriverGeoRedisRepository geoRedisRepository, DeliveryService deliveryService) {
        this.geoRedisRepository = geoRedisRepository;
        this.deliveryService = deliveryService;
    }

    @Scheduled(fixedDelay = 1000L)
    public void processExpiredDriverOffers() {
        Set<String> expiredOrderIds = geoRedisRepository.findExpiredCascadeOrderIds(Instant.now());
        for (String orderIdStr : expiredOrderIds) {
            try {
                log.info("10s driver offer expired for order {}, advancing cascade...", orderIdStr);
                deliveryService.advanceCascadeToNextDriver(UUID.fromString(orderIdStr));
            } catch (Exception e) {
                log.error("Failed to advance cascade for order {}: {}", orderIdStr, e.getMessage());
            }
        }
    }
}
