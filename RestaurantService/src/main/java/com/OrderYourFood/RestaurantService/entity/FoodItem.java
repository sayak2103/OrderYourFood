package com.OrderYourFood.RestaurantService.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "food_items")
public class FoodItem extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "restaurantId", nullable = false)
    private Restaurant restaurant;

    @Column(nullable = false)
    @NotBlank
    private String name;

    @Column
    private String description;

    @OneToMany(mappedBy = "foodItem", fetch = FetchType.LAZY)
    private Set<QtyDetail> qtyDetailList;

    @Column(nullable = false)
    private boolean isVeg;

    @Column
    private double proteinGramsPerServing;

    @Column
    private double caloriesPerServing;

    @Column
    private double servingSizeGrams;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "food_item_categories", joinColumns = @JoinColumn(name = "food_item_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false)
    private Set<FoodCategory> categories = new HashSet<>();

    @Column(nullable = false)
    private long reviewCount;

    @Column(nullable = false)
    @DecimalMin("0.0")
    @DecimalMax("5.0")
    private double rating;

    @Column(nullable = false)
    private double stockAvailable;

    protected FoodItem() {
    }

    public FoodItem(Restaurant restaurant, String name, String description, boolean isVeg,
                    double proteinGramsPerServing, double caloriesPerServing,
                    double servingSizeGrams, double stockAvailable) {
        this.restaurant = restaurant;
        this.name = name;
        this.description = description;
        this.isVeg = isVeg;
        this.proteinGramsPerServing = proteinGramsPerServing;
        this.caloriesPerServing = caloriesPerServing;
        this.servingSizeGrams = servingSizeGrams;
        this.stockAvailable = stockAvailable;
        this.reviewCount = 0L;
        this.rating = 0.0;
        this.qtyDetailList = new HashSet<>();
        this.categories = new HashSet<>();
    }

    public Restaurant getRestaurant() {
        return restaurant;
    }

    public void setRestaurant(Restaurant restaurant) {
        this.restaurant = restaurant;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Set<QtyDetail> getQtyDetailList() {
        return qtyDetailList;
    }

    public void addQtyDetail(QtyDetail qtyDetail){
        this.qtyDetailList.add(qtyDetail);
        qtyDetail.setFoodItem(this);
    }
    public void setQtyDetailList(Set<QtyDetail> qtyDetailList) {
        this.qtyDetailList = qtyDetailList;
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

    public Set<FoodCategory> getCategories() {
        return categories;
    }

    public void setCategories(Set<FoodCategory> categories) {
        this.categories = categories;
    }

    public long getReviewCount() {
        return reviewCount;
    }

    public void setReviewCount(long reviewCount) {
        this.reviewCount = reviewCount;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public double getStockAvailable() {
        return stockAvailable;
    }

    public void setStockAvailable(double stockAvailable) {
        this.stockAvailable = stockAvailable;
    }

    public void removeQtyDetail(QtyDetail qtyDetail) {
        this.qtyDetailList.remove(qtyDetail);
    }
}