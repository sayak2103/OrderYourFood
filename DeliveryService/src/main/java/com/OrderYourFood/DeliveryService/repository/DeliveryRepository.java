package com.OrderYourFood.DeliveryService.repository;

import com.OrderYourFood.DeliveryService.entity.Delivery;
import com.OrderYourFood.DeliveryService.entity.DeliveryStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DeliveryRepository extends JpaRepository<Delivery, UUID> {

    // Idempotency check when consuming Kafka DeliveryRequestEvent
    boolean existsByOrderId(UUID orderId);

    Optional<Delivery> findByOrderId(UUID orderId);

    // Pessimistic lock by deliveryId for stage transitions (Accept, Arrive, Pickup, Deliver)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT d FROM Delivery d WHERE d.id = :id")
    Optional<Delivery> lockById(@Param("id") UUID id);

    // Pessimistic lock by orderId (for Kafka callbacks or OrderService cancellations)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT d FROM Delivery d WHERE d.orderId = :orderId")
    Optional<Delivery> lockByOrderId(@Param("orderId") UUID orderId);

    // Driver UI: Fetch currently active delivery task on app load/refresh
    @Query("SELECT d FROM Delivery d WHERE d.driverId = :driverId AND d.status IN :activeStatuses")
    Optional<Delivery> findActiveDeliveryByDriverId(
            @Param("driverId") UUID driverId,
            @Param("activeStatuses") List<DeliveryStatus> activeStatuses
    );

    // Driver UI: Paginated completed delivery history
    Page<Delivery> findAllByDriverIdAndStatusOrderByDeliveredAtDesc(
            UUID driverId,
            DeliveryStatus status,
            Pageable pageable
    );

    // Driver UI: Calculate total earnings within a date range
    @Query("SELECT COALESCE(SUM(d.deliveryCharge), 0.0) FROM Delivery d " +
            "WHERE d.driverId = :driverId AND d.status = 'DELIVERED' " +
            "AND d.deliveredAt BETWEEN :start AND :end")
    double sumDriverEarningsBetween(
            @Param("driverId") UUID driverId,
            @Param("start") Instant start,
            @Param("end") Instant end
    );
}


