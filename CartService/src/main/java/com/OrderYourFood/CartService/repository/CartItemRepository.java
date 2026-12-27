package com.OrderYourFood.CartService.repository;

import com.OrderYourFood.CartService.entity.CartItem;
import com.OrderYourFood.CartService.entity.CartItemStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select ct from CartItem ct where ct.id = :id")
    public Optional<CartItem> lockById(UUID id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select ct from CartItem ct where ct.userId = :userId and ct.id = :id")
    public Optional<CartItem> lockByIdAndUserId(UUID id, UUID userId);

    public List<CartItem> findAllByUserIdAndCartItemStatus(UUID userId, CartItemStatus cartItemStatus);

    public List<CartItem> findAllByIdIn(List<UUID> ids);

}
