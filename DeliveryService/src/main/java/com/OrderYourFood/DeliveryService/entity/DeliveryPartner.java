package com.OrderYourFood.DeliveryService.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "delivery_partners")
public class DeliveryPartner extends BaseEntity {

    @Column
    private UUID driverId;

    @Column(nullable = false)
    private String name;

    private String phoneNumber;

    @Column(nullable = false)
    private boolean isOnline = false;

    @Column(nullable = false)
    private boolean isBusy = false;

    @Column
    private double rating = 5.0;
    @Column
    private long totalDeliveries = 0;
    @Column
    private Instant lastActiveAt;

    public DeliveryPartner() {}

    public DeliveryPartner(UUID driverId, String name, String phoneNumber) {
        this.driverId = driverId;
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.isOnline = false;
        this.isBusy = false;
        this.lastActiveAt = Instant.now();
    }

    // Getters and Setters
    public UUID getDriverId() { return driverId; }
    public String getName() { return name; }
    public String getPhoneNumber() { return phoneNumber; }
    public boolean isOnline() { return isOnline; }
    public void setOnline(boolean online) { isOnline = online; }
    public boolean isBusy() { return isBusy; }
    public void setBusy(boolean busy) { isBusy = busy; }
    public double getRating() { return rating; }
    public long getTotalDeliveries() { return totalDeliveries; }
    public void incrementDeliveries() { this.totalDeliveries++; }
    public Instant getLastActiveAt() { return lastActiveAt; }
    public void setLastActiveAt(Instant lastActiveAt) { this.lastActiveAt = lastActiveAt; }
}
