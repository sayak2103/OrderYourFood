package com.OrderYourFood.RestaurantService.service;

import com.OrderYourFood.RestaurantService.dto.OrderWrapper;
import com.OrderYourFood.RestaurantService.dto.RestaurantOrderWrapper;
import com.OrderYourFood.RestaurantService.dto.VerifyOtpRequest;
import com.OrderYourFood.RestaurantService.entity.Restaurant;
import com.OrderYourFood.RestaurantService.entity.RestaurantOrder;
import com.OrderYourFood.RestaurantService.entity.RestaurantOrderItem;
import com.OrderYourFood.RestaurantService.entity.RestaurantOrderStatus;
import com.OrderYourFood.RestaurantService.exception.InvalidArgumentException;
import com.OrderYourFood.RestaurantService.exception.ResourceNotFoundException;
import com.OrderYourFood.RestaurantService.repository.*;
import jakarta.transaction.Transactional;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
public class RestaurantOrderService {
    private final RestaurantRepository restaurantRepository;
    private final RestaurantOrderItemRepository orderItemRepository;
    private final RestaurantOrderRepository orderRepository;
    private final OrderConnection orderConnection;
    private final DeliveryConnection deliveryConnection;

    public RestaurantOrderService(RestaurantRepository restaurantRepository, RestaurantOrderItemRepository orderItemRepository, RestaurantOrderRepository orderRepository, OrderConnection orderConnection, DeliveryConnection deliveryConnection) {
        this.restaurantRepository = restaurantRepository;
        this.orderItemRepository = orderItemRepository;
        this.orderRepository = orderRepository;
        this.orderConnection = orderConnection;
        this.deliveryConnection = deliveryConnection;
    }

    @Transactional
    public RestaurantOrderWrapper createOrder(OrderWrapper order, UUID idempotenceKey, UUID userId){
        RestaurantOrder repeat = orderRepository.findByIdempotenceKey(idempotenceKey)
                .orElse(null);
        if(repeat!=null)
            return RestaurantOrderWrapper.from(repeat);

        Restaurant restaurant = restaurantRepository.findById(order.restaurantId())
                .orElseThrow(
                        ()->(new ResourceNotFoundException("Restaurant not found to place order"))
                );
        //
        RestaurantOrder restaurantOrder = new RestaurantOrder(
                order.restaurantId(),order.orderId(),userId, idempotenceKey, new ArrayList<>(), Duration.ofMinutes(0),order.amount()
        );

        List<RestaurantOrderItem> items =  order.orderItemList().stream()
                .map(
                        (item)->(new RestaurantOrderItem(restaurantOrder, item))
                )
                .toList();
        items.forEach(restaurantOrder::addOrderItem);
        orderRepository.save(restaurantOrder);
        return RestaurantOrderWrapper.from(restaurantOrder);
    }

    public List<RestaurantOrderWrapper> getRestaurantPendingOrders(UUID userId, UUID restaurantId){
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(
                        ()->(new ResourceNotFoundException("Could not find restaurant"))
                );
        if(!Objects.equals(restaurant.getUserId(),userId))
            throw new InvalidArgumentException("you are not the admin of this restaurant");
        //
        List<RestaurantOrder> orders = orderRepository.findAllByRestaurantIdAndStatusIn(restaurantId,
                List.of(RestaurantOrderStatus.PENDING)
        );
        return orders.stream().map(RestaurantOrderWrapper::from).toList();
    }

    public List<RestaurantOrderWrapper> getRestaurantActiveOrders(UUID userId, UUID restaurantId){
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(
                        ()->(new ResourceNotFoundException("Could not find restaurant"))
                );
        if(!Objects.equals(restaurant.getUserId(),userId))
            throw new InvalidArgumentException("you are not the admin of this restaurant");
        //
        List<RestaurantOrder> orders = orderRepository.findAllByRestaurantIdAndStatusIn(restaurantId,
                List.of(RestaurantOrderStatus.ACCEPTED)
        );
        return orders.stream().map(RestaurantOrderWrapper::from).toList();
    }

//    public Page getDriverDeliveryHistory(UUID driverId, int page, int size) {

        public Page getRestaurantAllOrders(UUID userId, UUID restaurantId, int page, int size){
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(
                        ()->(new ResourceNotFoundException("Could not find restaurant"))
                );
        if(!Objects.equals(restaurant.getUserId(),userId))
            throw new InvalidArgumentException("you are not the admin of this restaurant");
        //
        return orderRepository.findAllByRestaurantId(restaurantId, PageRequest.of(page, size))
                .map(RestaurantOrderWrapper::from);
    }

    @Transactional
    public void acceptOrder(UUID userId, UUID orderId, long durationMinutes){
        RestaurantOrder order = orderRepository.lockByOrderId(orderId)
                .orElseThrow(
                        ()->(new ResourceNotFoundException("Could not find order"))
                );
        Restaurant restaurant = restaurantRepository.findById(order.getRestaurantId())
                .orElseThrow(
                        ()->(new ResourceNotFoundException("Could not find restaurant"))
                );
        if(!Objects.equals(restaurant.getUserId(),userId))
            throw new InvalidArgumentException("you are not the admin of this restaurant");
        //
        order.setPreperationTime(Duration.ofMinutes(durationMinutes));
        order.setStatus(RestaurantOrderStatus.ACCEPTED);
        orderRepository.save(order);
        orderConnection.restaurantAccepted(orderId, durationMinutes);
    }

    @Transactional
    public void rejectOrder(UUID userId, UUID orderId, String msg){
        RestaurantOrder order = orderRepository.lockByOrderId(orderId)
                .orElseThrow(
                        ()->(new ResourceNotFoundException("Could not find order"))
                );
        Restaurant restaurant = restaurantRepository.findById(order.getRestaurantId())
                .orElseThrow(
                        ()->(new ResourceNotFoundException("Could not find restaurant"))
                );
        if(!Objects.equals(restaurant.getUserId(),userId))
            throw new InvalidArgumentException("you are not the admin of this restaurant");
        //
        order.setStatus(RestaurantOrderStatus.REJECTED);
        orderRepository.save(order);
        orderConnection.restaurantRejected(orderId, msg);
    }

    @Transactional
    public void orderPrepared(UUID userId, UUID orderId){
        RestaurantOrder order = orderRepository.lockByOrderId(orderId)
                .orElseThrow(
                        ()->(new ResourceNotFoundException("Could not find order"))
                );
        Restaurant restaurant = restaurantRepository.findById(order.getRestaurantId())
                .orElseThrow(
                        ()->(new ResourceNotFoundException("Could not find restaurant"))
                );
        if(!Objects.equals(restaurant.getUserId(),userId))
            throw new InvalidArgumentException("you are not the admin of this restaurant");
        //
        order.setStatus(RestaurantOrderStatus.COMPLETE);
        orderRepository.save(order);
        orderConnection.restaurantCompleted(orderId);
    }

    public @Nullable Boolean checkOrderPickup(UUID adminId, UUID orderId, VerifyOtpRequest req) {
        RestaurantOrder order = orderRepository.lockByOrderId(orderId)
                .orElseThrow(
                        ()->(new ResourceNotFoundException("Did not find the restaurant order"))
                );
        Restaurant restaurant = restaurantRepository.findById(order.getRestaurantId())
                .orElseThrow(
                        ()->(new ResourceNotFoundException("Could not find the resstaurant"))
                );
        if(!Objects.equals(restaurant.getUserId(), adminId))
            throw new InvalidArgumentException("Your are not an admin of the restaurant for this order.");

        deliveryConnection.checkOrderPickup(orderId, req);

        return true;
    }

}
