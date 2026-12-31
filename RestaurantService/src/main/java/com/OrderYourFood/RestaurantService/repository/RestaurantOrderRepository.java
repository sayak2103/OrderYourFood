package com.OrderYourFood.RestaurantService.repository;

import com.OrderYourFood.RestaurantService.entity.RestaurantOrder;
import com.OrderYourFood.RestaurantService.entity.RestaurantOrderStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RestaurantOrderRepository extends JpaRepository<RestaurantOrder, UUID> {
    Optional<RestaurantOrder> findByIdempotenceKey(UUID idempotenceKey);

    List<RestaurantOrder> findAllByStatus(RestaurantOrderStatus restaurantOrderStatus);

    List<RestaurantOrder> findAllByRestaurantIdAndStatusIn(UUID restaurantId, List<RestaurantOrderStatus> restaurantOrderStatus);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from RestaurantOrder o where o.id = :id")
    Optional<RestaurantOrder> lockByOrderId(UUID id);

    Page<RestaurantOrder> findAllByRestaurantId(UUID restaurantId, Pageable pageable);
}
