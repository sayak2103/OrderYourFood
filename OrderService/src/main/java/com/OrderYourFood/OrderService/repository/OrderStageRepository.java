package com.OrderYourFood.OrderService.repository;

import com.OrderYourFood.OrderService.entity.Order;
import com.OrderYourFood.OrderService.entity.OrderStage;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrderStageRepository extends JpaRepository<OrderStage, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select ot from OrderStage ot where ot.id = :id")
    public Optional<OrderStage> lockById(UUID id);

    public List<OrderStage> findAllByOrderOrderByCreatedAtAsc(Order order);


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select os from OrderStage os where os.order = :order and os.isActive=true")
    public Optional<OrderStage> findCurrentStageOfOrder(Order order);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select os from OrderStage os where os.order in :orders and os.isActive=true")
    List<OrderStage> findCurrentStageOfAllOrders(List<Order> orders);
}
