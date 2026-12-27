package com.OrderYourFood.RestaurantService.repository;

import com.OrderYourFood.RestaurantService.entity.FoodItem;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface FoodItemRepository extends JpaRepository<FoodItem, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select f from FoodItem f where f.id = :id")
    Optional<FoodItem> lockById(UUID id);
}
