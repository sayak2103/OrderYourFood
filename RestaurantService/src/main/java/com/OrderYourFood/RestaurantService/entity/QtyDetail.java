package com.OrderYourFood.RestaurantService.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

@Entity
@Table(name = "qty_details")
public class QtyDetail extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "food_item_id", nullable = false)
    private FoodItem foodItem;

    @Column(nullable = false)
    @NotBlank
    private String name; // e.g., "Half", "Full", "Regular", "Large"

    @Column(nullable = false)
    @Positive
    private double quantity; // e.g., 1.0 or 250.0

    @Column(name = "quantity_unit", nullable = false)
    @NotBlank
    private String quantityUnit; // e.g., "PLATE", "GRAMS", "ML", "PIECE"

    @Column(nullable = false)
    @PositiveOrZero
    private double price;

    @Column(nullable = false)
    private double stockPortionPerUnit;

    protected QtyDetail() {
    }

    public QtyDetail(FoodItem foodItem, String name, double quantity, String quantityUnit, double price, double stockPortionPerUnit) {
        this.foodItem = foodItem;
        this.name = name;
        this.quantity = quantity;
        this.quantityUnit = quantityUnit;
        this.price = price;
        this.stockPortionPerUnit = stockPortionPerUnit;
    }

    public double getStockPortionPerUnit() {
        return stockPortionPerUnit;
    }

    public void setStockPortionPerUnit(double stockPortionPerUnit) {
        this.stockPortionPerUnit = stockPortionPerUnit;
    }

    public FoodItem getFoodItem() {
        return foodItem;
    }

    public void setFoodItem(FoodItem foodItem) {
        this.foodItem = foodItem;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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
}