package com.OrderYourFood.OrderService.entity;

import com.OrderYourFood.OrderService.dto.AddonsWrapper;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.util.UUID;

@Entity
public class OrderAddons extends BaseEntity{

    @ManyToOne
    @JoinColumn(name = "itemId")
    OrderItem orderItem;
    @Column
    UUID addonId;
    @Column
    double price;
    @Column
    String quantity;
    @Column
    String name;

    public OrderAddons(OrderItem orderItem, UUID addonId, double price, String quantity, String name) {
        this.orderItem = orderItem;
        this.addonId = addonId;
        this.price = price;
        this.quantity = quantity;
        this.name = name;
    }

    public OrderAddons(AddonsWrapper addons) {
        this.addonId=addons.id();
        this.name=addons.name();
        this.quantity=addons.quantity();
        this.price=addons.price();
    }

    public OrderItem getOrderItem() {
        return orderItem;
    }

    public void setOrderItem(OrderItem orderItem) {
        this.orderItem = orderItem;
    }

    public UUID getAddonId() {
        return addonId;
    }

    public void setAddonId(UUID addonId) {
        this.addonId = addonId;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getQuantity() {
        return quantity;
    }

    public void setQuantity(String quantity) {
        this.quantity = quantity;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
