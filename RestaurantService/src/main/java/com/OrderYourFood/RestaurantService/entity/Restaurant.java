package com.OrderYourFood.RestaurantService.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;

import java.sql.Time;
import java.time.LocalTime;
import java.util.*;

@Entity
@Table(name = "restaurants")
public class Restaurant extends BaseEntity {

    @Column(nullable = false)
    private UUID userId;

    @Column(nullable = false)
    @NotBlank
    private String title;

    @Column
    private String subTitle;

    @Column
    private String imageUrl;

    @Column
    private UUID addressId;

    @Column(nullable = false)
    @DecimalMin("0.0")
    @DecimalMax("5.0")
    private double rating;

    @Column(nullable = false)
    private long reviewCount;

    @Column
    private LocalTime[] openTime;

    @Column
    private LocalTime[] closeTime;

    @OneToMany(mappedBy = "restaurant", fetch = FetchType.LAZY)
    private Set<FoodItem> menu;

    @OneToMany(mappedBy = "restaurant", fetch = FetchType.LAZY)
    private Set<Addons> addonsList;

    @Column
    private boolean isOpen;


    protected Restaurant() {
    }

    public Restaurant(UUID userId,String title, String subTitle, String imageUrl, LocalTime[] openTime, LocalTime[] closeTime) {
        this.userId = userId;
        this.title = title;
        this.subTitle = subTitle;
        this.imageUrl = imageUrl;
        this.addressId = null;
        this.rating = 0.0;
        this.reviewCount = 0L;
        this.openTime = openTime;
        this.closeTime = closeTime;
        this.addonsList = new HashSet<>();
        this.menu = new HashSet<>();
        this.isOpen = false;
    }

    public void setOthers(String title, String subTitle, String imageUrl, LocalTime[] openTime, LocalTime[] closeTime) {
        this.title = title;
        this.subTitle = subTitle;
        this.imageUrl = imageUrl;
        this.openTime = openTime;
        this.closeTime = closeTime;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSubTitle() {
        return subTitle;
    }

    public void setSubTitle(String subTitle) {
        this.subTitle = subTitle;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public UUID getAddressId() {
        return addressId;
    }

    public void setAddressId(UUID addressId) {
        this.addressId = addressId;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public long getReviewCount() {
        return reviewCount;
    }

    public void setReviewCount(long reviewCount) {
        this.reviewCount = reviewCount;
    }

    public LocalTime[] getOpenTime() {
        return openTime;
    }

    public void setOpenTime(LocalTime[] openTime) {
        this.openTime = openTime;
    }

    public LocalTime[] getCloseTime() {
        return closeTime;
    }

    public void setCloseTime(LocalTime[] closeTime) {
        this.closeTime = closeTime;
    }

    public Set<FoodItem> getMenu() {
        return menu;
    }
    public void addFoodItemToMenu(FoodItem foodItem){
        this.menu.add(foodItem);
        foodItem.setRestaurant(this);
    }
    public void removeFoodItem(FoodItem foodItem){
        this.menu.remove(foodItem);
    }
    public void setMenu(Set<FoodItem> menu) {
        this.menu = menu;
    }

    public Set<Addons> getAddonsList() {
        return addonsList;
    }

    public void addAddons(Addons addons){
        this.addonsList.add(addons);
        addons.setRestaurant(this);
    }
    public void removeAddons(Addons addons){
        this.addonsList.remove(addons);
    }
    public void setAddonsList(Set<Addons> addonsList) {
        this.addonsList = addonsList;
    }

    public void incrementReviewCount(){
        this.reviewCount++;
    }

    public boolean isOpen() {
        return this.isOpen;
    }
    public void open(){
        this.isOpen = true;
    }
    public void close(){
        this.isOpen = false;
    }
    public void toggleStatus() {
        this.isOpen = !this.isOpen;
    }
}