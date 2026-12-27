package com.OrderYourFood.RestaurantService.service;

import com.OrderYourFood.RestaurantService.dto.CreateFoodItemRequest;
import com.OrderYourFood.RestaurantService.dto.CreateQtyDetailRequest;
import com.OrderYourFood.RestaurantService.entity.FoodItem;
import com.OrderYourFood.RestaurantService.entity.QtyDetail;
import com.OrderYourFood.RestaurantService.entity.Restaurant;
import com.OrderYourFood.RestaurantService.exception.ResourceNotFoundException;
import com.OrderYourFood.RestaurantService.repository.FoodItemRepository;
import com.OrderYourFood.RestaurantService.repository.RestaurantRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class FoodItemService {
    private final FoodItemRepository foodItemRepository;
    private final RestaurantRepository restaurantRepository;
    private final QtyDetailService qtyDetailService;

    public FoodItemService(FoodItemRepository foodItemRepository, RestaurantRepository restaurantRepository, QtyDetailService qtyDetailService) {
        this.foodItemRepository = foodItemRepository;
        this.restaurantRepository = restaurantRepository;
        this.qtyDetailService = qtyDetailService;
    }

    @Transactional
    public FoodItem addFoodItem(UUID userId, CreateFoodItemRequest req){
        Restaurant restaurant = restaurantRepository.lockByUserIdAndId(userId, req.restaurantId())
                .orElseThrow(
                        ()-> new ResourceNotFoundException("Could not find Restaurant !")
                );
        FoodItem foodItem = new FoodItem(
                restaurant,req.name(),req.description(),req.isVeg(),
                req.proteinGramsPerServing(),req.caloriesPerServing(),req.servingSizeGrams(),
                req.stockAvailable()
        );
        restaurant.addFoodItemToMenu(foodItem);
        foodItemRepository.save(foodItem);
        restaurantRepository.save(restaurant);
        return foodItem;
    }

    @Transactional
    public void removeFoodItem(UUID userId, UUID id){
        FoodItem foodItem = foodItemRepository.lockById(id)
                .orElseThrow(
                        ()->(new ResourceNotFoundException("Could Not find food Item to delete"))
                );
        Restaurant restaurant = restaurantRepository.lockByUserIdAndId(userId, foodItem.getRestaurant().getId())
                .orElseThrow(
                        ()->new ResourceNotFoundException("Restaurant Not Found")
                );

        restaurant.removeFoodItem(foodItem);
        foodItemRepository.delete(foodItem);
        restaurantRepository.save(restaurant);
    }

    @Transactional
    public FoodItem updateStock(UUID userId, UUID foodItemId, double newStock) {
        FoodItem foodItem = foodItemRepository.lockById(foodItemId)
                .orElseThrow(
                        ()->(new ResourceNotFoundException("Could Not find food Item to delete"))
                );
        Restaurant restaurant = restaurantRepository.lockByUserIdAndId(userId, foodItem.getRestaurant().getId())
                .orElseThrow(
                        ()->new ResourceNotFoundException("Restaurant Not Found")
                );
        foodItem.setStockAvailable(newStock);
        foodItemRepository.save(foodItem);
        return foodItem;
    }

    @Transactional
    public QtyDetail addQtyDetail(UUID userId, CreateQtyDetailRequest req) {
        return qtyDetailService.addQtyDetail(userId, req);
    }

    @Transactional
    public void removeQtyDetail(UUID userId, UUID qtyDetailId){
        qtyDetailService.removeQtyDetail(userId, qtyDetailId);
    }
}
