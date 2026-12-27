package com.OrderYourFood.PaymentService.entity;

import jakarta.persistence.*;

import java.util.List;
import java.util.UUID;

@Entity
public class Refund  extends BaseEntity{
    @Column
    private UUID userId;

    @Column
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "refund_order_ids", joinColumns = @JoinColumn(name = "order_id"))
    private List<UUID> orderIds;

    @Column
    private UUID idempotenceKey;

    @Column
    private double amount;

    public Refund(){

    }

    public Refund(UUID userId, List<UUID> orderIds, UUID idempotenceKey, double amount) {
        this.userId = userId;
        this.orderIds = orderIds;
        this.idempotenceKey = idempotenceKey;
        this.amount = amount;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public List<UUID> getOrderIds() {
        return orderIds;
    }

    public void setOrderIds(List<UUID> orderIds) {
        this.orderIds = orderIds;
    }

    public UUID getIdempotenceKey() {
        return idempotenceKey;
    }

    public void setIdempotenceKey(UUID idempotenceKey) {
        this.idempotenceKey = idempotenceKey;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }
}
