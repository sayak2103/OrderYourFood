package com.OrderYourFood.RestaurantService.repository;

import com.OrderYourFood.RestaurantService.entity.QtyDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface QtyDetailRepository extends JpaRepository<QtyDetail, UUID> {
}
