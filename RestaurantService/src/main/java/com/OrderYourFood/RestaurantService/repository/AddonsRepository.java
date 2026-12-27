package com.OrderYourFood.RestaurantService.repository;

import com.OrderYourFood.RestaurantService.entity.Addons;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AddonsRepository extends JpaRepository<Addons, UUID> {
    List<Addons> findAllByIdIn(List<UUID> addonIds);
}
