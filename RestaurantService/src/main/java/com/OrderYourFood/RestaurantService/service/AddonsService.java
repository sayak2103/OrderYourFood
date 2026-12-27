package com.OrderYourFood.RestaurantService.service;

import com.OrderYourFood.RestaurantService.dto.CreateAddonsRequest;
import com.OrderYourFood.RestaurantService.entity.Addons;
import com.OrderYourFood.RestaurantService.entity.Restaurant;
import com.OrderYourFood.RestaurantService.exception.ResourceNotFoundException;
import com.OrderYourFood.RestaurantService.repository.AddonsRepository;
import com.OrderYourFood.RestaurantService.repository.RestaurantRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AddonsService {
    private final AddonsRepository addonsRepository;
    private final RestaurantRepository restaurantRepository;

    public AddonsService(AddonsRepository addonsRepository, RestaurantRepository restaurantRepository) {
        this.addonsRepository = addonsRepository;
        this.restaurantRepository = restaurantRepository;
    }

    @Transactional
    public Addons addAddons(UUID userId, CreateAddonsRequest req){
        Restaurant restaurant = restaurantRepository.lockByUserIdAndId(userId, req.restaurantId())
                .orElseThrow(
                        ()-> new ResourceNotFoundException("Could not find Restaurant !")
                );
        Addons addons = new Addons(restaurant, req.price(),req.quantity(),req.name());
        restaurant.addAddons(addons);
        addonsRepository.save(addons);
        restaurantRepository.save(restaurant);
        return addons;
    }

    @Transactional
    public void removeAddons(UUID userId, UUID id){
        Addons addons = addonsRepository.findById(id)
                .orElseThrow();
        Restaurant restaurant = restaurantRepository.lockByUserIdAndId(userId, addons.getRestaurant().getId())
                        .orElseThrow();
        restaurant.removeAddons(addons);
        addonsRepository.delete(addons);
        restaurantRepository.save(restaurant);
    }
}
