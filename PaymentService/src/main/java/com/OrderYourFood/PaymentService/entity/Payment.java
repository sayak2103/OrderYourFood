package com.OrderYourFood.PaymentService.entity;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Entity
public class Payment extends BaseEntity{

    @Column
    private UUID userId;

    @Column
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "payment_order_ids", joinColumns = @JoinColumn(name = "order_id"))
    private List<UUID> orderIds;

    @Column
    private UUID idempotenceKey;

    @Column
    private double amount;

    @Column
    private PaymentStatus status;

    @Column
    private Instant triggerAt;
    //

    @Column
    private Instant publishedAt;

    @Column
    private Instant expiryTriggerAt;

    @Column
    private Instant expiryPublishedAt;

    public Payment(){

    }

    public Payment(UUID userId, List<UUID> orderIds, UUID idempotenceKey, double amount, PaymentStatus status,long paymentCompleteDelaySeconds, long expiryDelay) {
        this.userId = userId;
        this.orderIds = orderIds;
        this.idempotenceKey = idempotenceKey;
        this.amount = amount;
        this.status = status;
        this.triggerAt = Instant.now().plusSeconds(paymentCompleteDelaySeconds);
        this.expiryTriggerAt = Instant.now().plusSeconds(expiryDelay);
        this.publishedAt=null;
        this.expiryPublishedAt = null;
    }

    public Instant getExpiryTriggerAt() {
        return expiryTriggerAt;
    }

    public void setExpiryTriggerAt(Instant expiryTriggerAt) {
        this.expiryTriggerAt = expiryTriggerAt;
    }

    public Instant getExpiryPublishedAt() {
        return expiryPublishedAt;
    }

    public void setExpiryPublishedAt(Instant expiryPublishedAt) {
        this.expiryPublishedAt = expiryPublishedAt;
    }

    public Instant getPublishedAt() {
        return publishedAt;
    }

    public void setPublishedAt(Instant publishedAt) {
        this.publishedAt = publishedAt;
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

    public PaymentStatus getStatus() {
        return status;
    }

    public void setStatus(PaymentStatus status) {
        this.status = status;
    }

    public Instant getTriggerAt() {
        return triggerAt;
    }

    public void setTriggerAt(Instant triggerAt) {
        this.triggerAt = triggerAt;
    }

    public void setTriggerAt(long deltaSeconds){
        this.triggerAt = Instant.now().plusSeconds(deltaSeconds);
    }
}
