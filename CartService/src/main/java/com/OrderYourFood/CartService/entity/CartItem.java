package com.OrderYourFood.CartService.entity;

import jakarta.persistence.*;

import java.util.*;

@Entity
@Table(name = "cart_items")
public class CartItem extends BaseEntity{

    @Column(nullable = false)
    private UUID userId;

    @Column
    private UUID foodItemId;

    @Column
    private UUID qtyDetailId;

    @Column
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name = "cartItem_addon_ids",
            joinColumns = @JoinColumn(name = "id")
    )
    private Set<UUID> addonList;

    @Column
    @Enumerated(EnumType.STRING)
    private CartItemStatus cartItemStatus;

    @Column(nullable = false)
    private int groupQuantity;

    @Column
    private String note;

    public CartItem(){

    }

    public CartItem(UUID userId, UUID foodItemId, UUID qtyDetailId) {
        this.userId = userId;
        this.foodItemId = foodItemId;
        this.qtyDetailId = qtyDetailId;
        this.addonList = new HashSet<>();
        this.groupQuantity = 1;
        this.cartItemStatus = CartItemStatus.ACTIVE;
    }

    public void incrementQuantity(){
        this.groupQuantity++;
    }
    public void decrementQuantity(){
        this.groupQuantity--;
    }
    public void addAddon(UUID addon){
        this.addonList.add(addon);
    }

    public void removeAddon(UUID addon){
        this.addonList.remove(addon);
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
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

    public Set<UUID> getAddonList() {
        return addonList;
    }

    public void setAddonList(Set<UUID> addonList) {
        this.addonList = addonList;
    }

    public CartItemStatus getCartItemStatus() {
        return cartItemStatus;
    }

    public void setCartItemStatus(CartItemStatus cartItemStatus) {
        this.cartItemStatus = cartItemStatus;
    }

    public int getGroupQuantity() {
        return groupQuantity;
    }

    public void setGroupQuantity(int groupQuantity) {
        this.groupQuantity = groupQuantity;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
