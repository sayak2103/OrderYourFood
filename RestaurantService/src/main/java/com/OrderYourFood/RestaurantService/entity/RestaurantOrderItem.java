package com.OrderYourFood.RestaurantService.entity;

import com.OrderYourFood.RestaurantService.dto.AddonsWrapper;
import com.OrderYourFood.RestaurantService.dto.CartItemInfoResponse;
import jakarta.persistence.*;

import java.util.List;
import java.util.UUID;

@Entity
public class RestaurantOrderItem extends BaseEntity{

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "OrderId")
    RestaurantOrder restaurantOrder;

    @Column
    UUID foodItemId;

    @Column
    String foodItemName;

    @Column
    boolean isVeg;

    @Column
    UUID qtyDetailId;

    @Column
    String qtyDetailName;

    @Column
    double quantity;

    @Column
    String quantityUnit;

    @Column
    double price;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name = "restaurant_order_item_addons",
            joinColumns = @JoinColumn(name = "id")
    )
    List<UUID> addonsList;

    @Column
    double totalPrice;

    @Column
    double prepTime;

    @Column
    double groupQuantity;

    public RestaurantOrderItem(){

    }

    public RestaurantOrderItem(RestaurantOrder restaurantOrder, UUID foodItemId, String foodItemName, boolean isVeg, UUID qtyDetailId, String qtyDetailName, double quantity, String quantityUnit, double price, List<AddonsWrapper> addonsList, double totalPrice, double prepTime, double groupQuantity) {
        this.restaurantOrder = restaurantOrder;
        this.foodItemId = foodItemId;
        this.foodItemName = foodItemName;
        this.isVeg = isVeg;
        this.qtyDetailId = qtyDetailId;
        this.qtyDetailName = qtyDetailName;
        this.quantity = quantity;
        this.quantityUnit = quantityUnit;
        this.price = price;
        this.addonsList = addonsList.stream().map(AddonsWrapper::id).toList();
        this.totalPrice = totalPrice;
        this.prepTime = prepTime;
        this.groupQuantity = groupQuantity;
    }

    public RestaurantOrderItem(RestaurantOrder order, CartItemInfoResponse cartItem){
        this.restaurantOrder = order;
        this.foodItemId = cartItem.foodItemId();
        this.foodItemName = cartItem.foodItemName();
        this.isVeg = cartItem.isVeg();
        qtyDetailId = cartItem.qtyDetailId();
        qtyDetailName = cartItem.qtyDetailName();
        this.quantity = cartItem.quantity();
        this.quantityUnit = cartItem.quantityUnit();
        this.price = cartItem.price();
        this.addonsList = cartItem.addonsList().stream().map(AddonsWrapper::id).toList();
        this.totalPrice = cartItem.totalPrice();
        this.prepTime = cartItem.prepTime();
        this.groupQuantity = cartItem.groupQuantity();
    }

    public RestaurantOrder getRestaurantOrder() {
        return restaurantOrder;
    }

    public void setRestaurantOrder(RestaurantOrder restaurantOrder) {
        this.restaurantOrder = restaurantOrder;
    }

    public UUID getFoodItemId() {
        return foodItemId;
    }

    public void setFoodItemId(UUID foodItemId) {
        this.foodItemId = foodItemId;
    }

    public String getFoodItemName() {
        return foodItemName;
    }

    public void setFoodItemName(String foodItemName) {
        this.foodItemName = foodItemName;
    }

    public boolean isVeg() {
        return isVeg;
    }

    public void setVeg(boolean veg) {
        isVeg = veg;
    }

    public UUID getQtyDetailId() {
        return qtyDetailId;
    }

    public void setQtyDetailId(UUID qtyDetailId) {
        this.qtyDetailId = qtyDetailId;
    }

    public String getQtyDetailName() {
        return qtyDetailName;
    }

    public void setQtyDetailName(String qtyDetailName) {
        this.qtyDetailName = qtyDetailName;
    }

    public double getQuantity() {
        return quantity;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }

    public String getQuantityUnit() {
        return quantityUnit;
    }

    public void setQuantityUnit(String quantityUnit) {
        this.quantityUnit = quantityUnit;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public List<UUID> getAddonsList() {
        return addonsList;
    }

    public void setAddonsList(List<UUID> addonsList) {
        this.addonsList = addonsList;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public double getPrepTime() {
        return prepTime;
    }

    public void setPrepTime(double prepTime) {
        this.prepTime = prepTime;
    }

    public double getGroupQuantity() {
        return groupQuantity;
    }

    public void setGroupQuantity(double groupQuantity) {
        this.groupQuantity = groupQuantity;
    }
}
