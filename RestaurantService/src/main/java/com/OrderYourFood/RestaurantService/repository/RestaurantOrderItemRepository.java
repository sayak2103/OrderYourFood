package com.OrderYourFood.RestaurantService.repository;

import com.OrderYourFood.RestaurantService.entity.RestaurantOrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface RestaurantOrderItemRepository extends JpaRepository<RestaurantOrderItem, UUID> {
}
