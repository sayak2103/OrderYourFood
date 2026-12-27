package com.OrderYourFood.RestaurantService.service;

import com.OrderYourFood.RestaurantService.dto.CreateQtyDetailRequest;
import com.OrderYourFood.RestaurantService.entity.FoodItem;
import com.OrderYourFood.RestaurantService.entity.QtyDetail;
import com.OrderYourFood.RestaurantService.entity.Restaurant;
import com.OrderYourFood.RestaurantService.exception.InvalidArgumentException;
import com.OrderYourFood.RestaurantService.exception.ResourceNotFoundException;
import com.OrderYourFood.RestaurantService.repository.FoodItemRepository;
import com.OrderYourFood.RestaurantService.repository.QtyDetailRepository;
import com.OrderYourFood.RestaurantService.repository.RestaurantRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class QtyDetailService {
    private final QtyDetailRepository qtyDetailRepository;
    private final FoodItemRepository foodItemRepository;
    private final RestaurantRepository restaurantRepository;

    public QtyDetailService(QtyDetailRepository qtyDetailRepository, FoodItemRepository foodItemRepository, RestaurantRepository restaurantRepository) {
        this.qtyDetailRepository = qtyDetailRepository;
        this.foodItemRepository = foodItemRepository;
        this.restaurantRepository = restaurantRepository;
    }

    @Transactional
    public QtyDetail addQtyDetail(UUID userId, CreateQtyDetailRequest req){
        FoodItem foodItem = foodItemRepository.lockById(req.foodItemId())
                .orElseThrow(
                        ()-> new ResourceNotFoundException("Could not find Restaurant !")
                );
        Restaurant restaurant = restaurantRepository.lockByUserIdAndId(userId, foodItem.getRestaurant().getId())
                .orElseThrow(
                        () -> (new ResourceNotFoundException("The restaurant is not owned by you."))
                );
        if(req.price() <= 0 || req.stockPortionPerUnit() <= 0)
            throw new InvalidArgumentException("price and stock portion must be >0");
        QtyDetail qtyDetail = new QtyDetail(
                foodItem,req.name(),req.quantity(),req.quantityUnit(), req.price(), req.stockPortionPerUnit()
        );
        foodItem.addQtyDetail(qtyDetail);
        qtyDetailRepository.save(qtyDetail);
        foodItemRepository.save(foodItem);
        return qtyDetail;
    }

    @Transactional
    public void removeQtyDetail(UUID userId, UUID id){
        QtyDetail qtyDetail = qtyDetailRepository.findById(id)
                .orElseThrow(
                        () -> (new ResourceNotFoundException("Qty Detail not found , or already deleted."))
                );
        FoodItem foodItem = foodItemRepository.lockById(qtyDetail.getFoodItem().getId())
                .orElseThrow(
                        () -> (new ResourceNotFoundException("foodItem not found"))
                );
        Restaurant restaurant = restaurantRepository.lockByUserIdAndId(userId, foodItem.getRestaurant().getId())
                        .orElseThrow(
                                ()->(new ResourceNotFoundException("The restaurant is not owned by you ."))
                        );
        foodItem.removeQtyDetail(qtyDetail);
        qtyDetailRepository.delete(qtyDetail);
        foodItemRepository.save(foodItem);
    }
}

