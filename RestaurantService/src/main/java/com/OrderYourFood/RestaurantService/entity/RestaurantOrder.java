package com.OrderYourFood.RestaurantService.entity;

import jakarta.persistence.*;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

@Entity
public class RestaurantOrder extends BaseEntity{

    @Column
    private UUID restaurantId;

    @Column
    private UUID orderId;

    @Column
    private UUID userId;

    @Column
    private UUID idempotenceKey;

    @Column
    @OneToMany(mappedBy = "restaurantOrder")
    private List<RestaurantOrderItem> orderItemList;

    @Column
    private Duration preperationTime;

    @Column
    private double amount;

    @Column
    @Enumerated(value = EnumType.STRING)
    private RestaurantOrderStatus status;

    public RestaurantOrder(){

    }

    public RestaurantOrder(UUID restaurantId, UUID orderId,UUID userId, UUID idempotenceKey, List<RestaurantOrderItem> orderItemList, Duration preperationTime, double amount) {
        this.restaurantId = restaurantId;
        this.orderId = orderId;
        this.userId = userId;
        this.idempotenceKey = idempotenceKey;
        this.orderItemList = orderItemList;
        this.preperationTime = preperationTime;
        this.amount = amount;
        this.status = RestaurantOrderStatus.PENDING;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public void addOrderItem(RestaurantOrderItem item){
        this.orderItemList.add(item);
        item.restaurantOrder = this;
    }

    public RestaurantOrderStatus getStatus() {
        return status;
    }

    public void setStatus(RestaurantOrderStatus status) {
        this.status = status;
    }

    public UUID getRestaurantId() {
        return restaurantId;
    }

    public void setRestaurantId(UUID restaurantId) {
        this.restaurantId = restaurantId;
    }

    public UUID getOrderId() {
        return orderId;
    }

    public void setOrderId(UUID orderId) {
        this.orderId = orderId;
    }

    public UUID getIdempotenceKey() {
        return idempotenceKey;
    }

    public void setIdempotenceKey(UUID idempotenceKey) {
        this.idempotenceKey = idempotenceKey;
    }

    public List<RestaurantOrderItem> getOrderItemList() {
        return orderItemList;
    }

    public void setOrderItemList(List<RestaurantOrderItem> orderItemList) {
        this.orderItemList = orderItemList;
    }

    public Duration getPreperationTime() {
        return preperationTime;
    }

    public void setPreperationTime(Duration preperationTime) {
        this.preperationTime = preperationTime;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }
}
