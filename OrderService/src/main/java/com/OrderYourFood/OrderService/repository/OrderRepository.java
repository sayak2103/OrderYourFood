package com.OrderYourFood.OrderService.repository;

import com.OrderYourFood.OrderService.entity.Order;
import com.OrderYourFood.OrderService.entity.OrderStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrderRepository extends JpaRepository<Order, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select ot from Order ot where ot.id = :id")
    public Optional<Order> lockById(UUID id);


    public Optional<Order> findByIdempotenceKey(UUID idempotenceKey);

    List<Order> findAllByIdIn(List<UUID> orderIds);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select od from Order od where od.id in :orderIds")
    List<Order> lockAllByIdIn(List<UUID> orderIds);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select od from Order od where od.paymentId = :paymentId")
    List<Order> lockAllByPaymentId(UUID paymentId);

    List<Order> findAllByUserId(UUID id);

    @Query("SELECT o FROM Order o JOIN o.orderStageList s WHERE o.userId = :id AND s.isActive = true AND s.status NOT IN :excludedStatuses")
    List<Order> findAllActiveByUserId(@Param("id") UUID id, @Param("excludedStatuses") List<OrderStatus> excludedStatuses);


    Optional<Order> findAllByIdAndUserId(UUID orderId, UUID userId);

    List<Order> findAllByRestaurantId(UUID restaurantId);
}
