package com.OrderYourFood.OrderService.entity;

import com.OrderYourFood.OrderService.dto.AddonsWrapper;
import com.OrderYourFood.OrderService.dto.CartItemInfoResponse;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
public class OrderItem extends BaseEntity{

    @ManyToOne
    @JoinColumn(name = "orderId")
    Order order;

    @Column
    String foodItemName;

    @Column
    boolean isVeg;

    @Column
    double proteinGramsPerServing;
    @Column
    double caloriesPerServing;
    @Column
    double servingSizeGrams;

    @Column
    UUID foodItemId;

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

    @OneToMany(mappedBy = "orderItem")
    List<OrderAddons> addonsList;

    @Column
    double totalPrice;
    @Column
    double prepTime;
    @Column
    double groupQuantity;

    public OrderItem(){

    }

    public OrderItem(Order order, String foodItemName, boolean isVeg, double proteinGramsPerServing, double caloriesPerServing, double servingSizeGrams, UUID foodItemId, UUID qtyDetailId, String qtyDetailName, double quantity, String quantityUnit, double price, List<OrderAddons> addonsList, double totalPrice, double prepTime, double groupQuantity) {
        this.order = order;
        this.foodItemName = foodItemName;
        this.isVeg = isVeg;
        this.proteinGramsPerServing = proteinGramsPerServing;
        this.caloriesPerServing = caloriesPerServing;
        this.servingSizeGrams = servingSizeGrams;
        this.foodItemId = foodItemId;
        this.qtyDetailId = qtyDetailId;
        this.qtyDetailName = qtyDetailName;
        this.quantity = quantity;
        this.quantityUnit = quantityUnit;
        this.price = price;
        this.addonsList = addonsList;
        this.totalPrice = totalPrice;
        this.prepTime = prepTime;
        this.groupQuantity = groupQuantity;
    }

    public OrderItem(CartItemInfoResponse cartItem){
        this.foodItemId = cartItem.foodItemId();
        this.qtyDetailId= cartItem.qtyDetailId();
        this.foodItemName = cartItem.foodItemName();
        this.isVeg = cartItem.isVeg();
        this.proteinGramsPerServing = cartItem.proteinGramsPerServing();
        this.caloriesPerServing = cartItem.caloriesPerServing();
        this.servingSizeGrams = cartItem.servingSizeGrams();
        this.qtyDetailName = cartItem.qtyDetailName();
        this.quantity = cartItem.quantity();
        this.quantityUnit = cartItem.quantityUnit();
        this.price = cartItem.price();
        this.addonsList = new ArrayList<>();
        this.totalPrice = cartItem.totalPrice();
        this.prepTime = cartItem.prepTime();
        this.groupQuantity = cartItem.groupQuantity();
    }

    public UUID getFoodItemId() {
        return foodItemId;
    }

    public void setFoodItemId(UUID foodItemId) {
        this.foodItemId = foodItemId;
    }

    public UUID getQtyDetailId() {
        return qtyDetailId;
    }

    public void setQtyDetailId(UUID qtyDetailId) {
        this.qtyDetailId = qtyDetailId;
    }

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        order.addOrderItem(this);
        this.order = order;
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

    public double getProteinGramsPerServing() {
        return proteinGramsPerServing;
    }

    public void setProteinGramsPerServing(double proteinGramsPerServing) {
        this.proteinGramsPerServing = proteinGramsPerServing;
    }

    public double getCaloriesPerServing() {
        return caloriesPerServing;
    }

    public void setCaloriesPerServing(double caloriesPerServing) {
        this.caloriesPerServing = caloriesPerServing;
    }

    public double getServingSizeGrams() {
        return servingSizeGrams;
    }

    public void setServingSizeGrams(double servingSizeGrams) {
        this.servingSizeGrams = servingSizeGrams;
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

    public List<OrderAddons> getAddonsList() {
        return addonsList;
    }

    public void setAddonsList(List<OrderAddons> addonsList) {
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
