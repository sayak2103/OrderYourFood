package com.OrderYourFood.OrderService.repository;

import com.OrderYourFood.OrderService.entity.Order;
import com.OrderYourFood.OrderService.entity.OrderItem;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select ot from OrderItem ot where ot.id = :id")
    public Optional<OrderItem> lockById(UUID id);

    public List<OrderItem> findAllByOrder(Order order);


}
