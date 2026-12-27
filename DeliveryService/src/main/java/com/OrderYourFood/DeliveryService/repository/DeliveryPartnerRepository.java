package com.OrderYourFood.DeliveryService.repository;

import com.OrderYourFood.DeliveryService.entity.DeliveryPartner;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Repository
public interface DeliveryPartnerRepository extends JpaRepository<DeliveryPartner, UUID> {

    // Lock driver row before toggling online/busy state or assigning a delivery
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT dp FROM DeliveryPartner dp WHERE dp.driverId = :driverId")
    Optional<DeliveryPartner> lockByDriverId(@Param("driverId") UUID driverId);

    // Filter Redis GEO candidate IDs to ensure they are truly online and not busy in DB
    @Query("SELECT dp.driverId FROM DeliveryPartner dp WHERE dp.driverId IN :driverIds AND dp.isOnline = true AND dp.isBusy = false")
    Set<UUID> findAvailableDriverIdsIn(@Param("driverIds") List<UUID> driverIds);
}

