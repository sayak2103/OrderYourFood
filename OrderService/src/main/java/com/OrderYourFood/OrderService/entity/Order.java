package com.OrderYourFood.OrderService.entity;

import com.OrderYourFood.OrderService.dto.CartResponse;
import jakarta.persistence.*;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "orders")
public class Order extends BaseEntity {

    @Column
    private UUID paymentId;

    @Column(nullable = false)
    private UUID restaurantId;

    @Column(nullable = false)
    private UUID userId;

    @Column
    private UUID deliveryId;

    @Column(nullable = false)
    private double amount;

    @Column(nullable = false)
    private double itemCount;

    @Column
    @OneToMany(mappedBy = "order")
    private List<OrderItem> orderItemList;

    @Column
    @OneToMany(mappedBy = "order")
    private List<OrderStage> orderStageList;

    @Column
    private UUID idempotenceKey;

    @Column
    private double deliveryCharge;

    @Column
    private double comission;

    @Column
    private Instant prepCompleteTime;

    @Column
    private Instant estimatedDeliveryTime;

    @Column
    private String CustomerAddressString;
    @Column
    private double CustomerLatitude;
    @Column
    private double CustomerLongitude;

    @Column
    private String RestaurantAddressString;
    @Column
    private double RestaurantLatitude;
    @Column
    private double RestaurantLongitude;

    @Column
    private double deliveryComission;
    @Column
    private Duration deliveryDuration;

    @Column
    private String otp;

    public Order(){

    }

    public Order(UUID paymentId, UUID restaurantId, UUID userId, UUID deliveryId, double amount, double itemCount, List<OrderItem> orderItemList, UUID idempotenceKey, CartResponse.DeliveryInfo deliveryInfo){
        this.paymentId = paymentId;
        this.restaurantId = restaurantId;
        this.userId = userId;
        this.deliveryId = deliveryId;
        this.amount = amount;
        this.itemCount = itemCount;
        this.orderItemList = orderItemList;
        this.orderStageList = new ArrayList<>();
        this.idempotenceKey = idempotenceKey;
        this.deliveryCharge = deliveryInfo.deliveryCharge();
        this.comission = Math.min(100, 0.1*amount);
        this.deliveryComission = Math.min(100, 0.1*deliveryCharge);
        this.prepCompleteTime = null;
        this.estimatedDeliveryTime = null;
        this.CustomerLatitude = deliveryInfo.toLatitude();
        this.CustomerLongitude = deliveryInfo.toLongitude();
        this.CustomerAddressString = deliveryInfo.fromAddressString();
        this.deliveryDuration = deliveryInfo.deliveryDuration();
        this.RestaurantAddressString = deliveryInfo.fromAddressString();
        this.RestaurantLatitude = deliveryInfo.fromLatitude();
        this.RestaurantLongitude = deliveryInfo.fromLongitude();
        this.otp = generateNewOtp(4);
    }

    public String generateNewOtp(int length){
        StringBuilder str = new StringBuilder();
        for(int i=0;i<length;i++)
            str.append((int)(Math.random()*10D));
        return str.toString();
    }

    public String getOtp() {
        return otp;
    }

    public String getCustomerAddressString() {
        return CustomerAddressString;
    }

    public void setCustomerAddressString(String customerAddressString) {
        this.CustomerAddressString = customerAddressString;
    }

    public String getRestaurantAddressString() {
        return RestaurantAddressString;
    }

    public void setRestaurantAddressString(String restaurantAddressString) {
        this.RestaurantAddressString = restaurantAddressString;
    }

    public double getRestaurantLatitude() {
        return RestaurantLatitude;
    }

    public void setRestaurantLatitude(double restaurantLatitude) {
        this.RestaurantLatitude = restaurantLatitude;
    }

    public double getRestaurantLongitude() {
        return RestaurantLongitude;
    }

    public void setRestaurantLongitude(double restaurantLongitude) {
        this.RestaurantLongitude = restaurantLongitude;
    }

    public double getDeliveryComission() {
        return deliveryComission;
    }

    public void setDeliveryComission(double deliveryComission) {
        this.deliveryComission = deliveryComission;
    }

    public Duration getDeliveryDuration() {
        return deliveryDuration;
    }

    public void setDeliveryDuration(Duration deliveryDuration) {
        this.deliveryDuration = deliveryDuration;
    }

    public double getCustomerLatitude() {
        return CustomerLatitude;
    }

    public void setCustomerLatitude(double customerLatitude) {
        this.CustomerLatitude = customerLatitude;
    }

    public double getCustomerLongitude() {
        return CustomerLongitude;
    }

    public void setCustomerLongitude(double customerLongitude) {
        this.CustomerLongitude = customerLongitude;
    }

    public Instant getEstimatedDeliveryTime() {
        return estimatedDeliveryTime;
    }

    public void setEstimatedDeliveryTime(Instant estimatedDeliveryTime) {
        this.estimatedDeliveryTime = estimatedDeliveryTime;
    }

    public double getComission() {
        return comission;
    }

    public void setComission(double comission) {
        this.comission = comission;
    }

    public Instant getPrepCompleteTime() {
        return prepCompleteTime;
    }

    public void setPrepCompleteTime(Instant prepCompleteTime) {
        this.prepCompleteTime = prepCompleteTime;
    }

    public double getDeliveryCharge() {
        return deliveryCharge;
    }

    public void setDeliveryCharge(double deliveryCharge) {
        this.deliveryCharge = deliveryCharge;
    }

    public UUID getIdempotenceKey() {
        return idempotenceKey;
    }

    public void setIdempotenceKey(UUID idempotenceKey) {
        this.idempotenceKey = idempotenceKey;
    }

    public UUID getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(UUID paymentId) {
        this.paymentId = paymentId;
    }

    public UUID getRestaurantId() {
        return restaurantId;
    }

    public void setRestaurantId(UUID restaurantId) {
        this.restaurantId = restaurantId;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public UUID getDeliveryId() {
        return deliveryId;
    }

    public void setDeliveryId(UUID deliveryId) {
        this.deliveryId = deliveryId;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public double getItemCount() {
        return itemCount;
    }

    public void setItemCount(double itemCount) {
        this.itemCount = itemCount;
    }

    public List<OrderItem> getOrderItemList() {
        return orderItemList;
    }

    public void setOrderItemList(List<OrderItem> orderItemList) {
        this.orderItemList = orderItemList;
    }

    public void addOrderItem(OrderItem item){
        this.orderItemList.add(item);
        item.setOrder(this);
    }

    public List<OrderStage> getOrderStageList() {
        return orderStageList;
    }

    public void setOrderStageList(List<OrderStage> orderStageList) {
        this.orderStageList = orderStageList;
    }

    public void updateOrderStage(OrderStage stage){
        this.orderStageList.add(stage);
        stage.setOrder(this);
        stage.setActive(true);
    }
}
