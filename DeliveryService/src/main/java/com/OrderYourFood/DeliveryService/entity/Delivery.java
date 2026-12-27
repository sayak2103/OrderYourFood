package com.OrderYourFood.DeliveryService.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "deliveries")
public class Delivery extends BaseEntity{

    @Column(nullable = false, unique = true)
    private UUID orderId; // Ensures idempotency for Kafka messages

    @Column(nullable = false)
    private UUID customerId;

    @Column(nullable = false)
    private UUID restaurantId;

    @Column
    private UUID driverId; // Null until assigned

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeliveryStatus status;

    // Pickup Details (Restaurant)
    @Column(length = 1000)
    private String pickupAddress;
    @Column
    private double pickupLat;
    @Column
    private double pickupLng;

    // Dropoff Details (Customer)
    @Column(length = 1000)
    private String dropoffAddress;
    @Column
    private double dropoffLat;
    @Column
    private double dropoffLng;

    @Column
    private double deliveryCharge;
    @Column
    private long estimatedDeliveryDurationSeconds;

    @Column(length = 6)
    private String pickUpOtp;

    @Column
    private Instant assignedAt;
    @Column
    private Instant pickedUpAt;
    @Column
    private Instant deliveredAt;

    public Delivery() {}

    public Delivery(UUID orderId, UUID customerId, UUID restaurantId,
                    String pickupAddress, double pickupLat, double pickupLng,
                    String dropoffAddress, double dropoffLat, double dropoffLng,
                    double deliveryCharge, long estimatedDeliveryDurationSeconds, String deliveryOtp) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.restaurantId = restaurantId;
        this.status = DeliveryStatus.SEARCHING_DRIVER;
        this.pickupAddress = pickupAddress;
        this.pickupLat = pickupLat;
        this.pickupLng = pickupLng;
        this.dropoffAddress = dropoffAddress;
        this.dropoffLat = dropoffLat;
        this.dropoffLng = dropoffLng;
        this.deliveryCharge = deliveryCharge;
        this.estimatedDeliveryDurationSeconds = estimatedDeliveryDurationSeconds;
        this.pickUpOtp = deliveryOtp;
    }

    // Getters and Setters
    public UUID getOrderId() { return orderId; }
    public UUID getCustomerId() { return customerId; }
    public UUID getRestaurantId() { return restaurantId; }
    public UUID getDriverId() { return driverId; }
    public void setDriverId(UUID driverId) { this.driverId = driverId; }
    public DeliveryStatus getStatus() { return status; }
    public void setStatus(DeliveryStatus status) { this.status = status; }
    public String getPickupAddress() { return pickupAddress; }
    public double getPickupLat() { return pickupLat; }
    public double getPickupLng() { return pickupLng; }
    public String getDropoffAddress() { return dropoffAddress; }
    public double getDropoffLat() { return dropoffLat; }
    public double getDropoffLng() { return dropoffLng; }
    public double getDeliveryCharge() { return deliveryCharge; }
    public long getEstimatedDeliveryDurationSeconds() { return estimatedDeliveryDurationSeconds; }
    public String getPickUpOtp() { return pickUpOtp; }
    public Instant getAssignedAt() { return assignedAt; }
    public void setAssignedAt(Instant assignedAt) { this.assignedAt = assignedAt; }
    public Instant getPickedUpAt() { return pickedUpAt; }
    public void setPickedUpAt(Instant pickedUpAt) { this.pickedUpAt = pickedUpAt; }
    public Instant getDeliveredAt() { return deliveredAt; }
    public void setDeliveredAt(Instant deliveredAt) { this.deliveredAt = deliveredAt; }
}
