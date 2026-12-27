package com.OrderYourFood.OrderService.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class OrderStage extends BaseEntity{

    @ManyToOne
    @JoinColumn(name = "orderId")
    private Order order;

    @Column
    private OrderStatus status;

    @Column
    private boolean isActive;

    @Column
    private String note;

    public OrderStage(){

    }

    public OrderStage(OrderStatus status, boolean isActive, String note) {
        this.status = status;
        this.isActive = isActive;
        this.note = note;
    }

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
