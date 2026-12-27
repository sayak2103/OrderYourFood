package com.OrderYourFood.OrderService.repository;

import com.OrderYourFood.OrderService.entity.OrderAddons;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface OrderAddonsRepository extends JpaRepository<OrderAddons, UUID> {
}
