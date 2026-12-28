package com.OrderYourFood.DeliveryService.dto;

import com.OrderYourFood.DeliveryService.entity.Delivery;
import com.OrderYourFood.DeliveryService.entity.DeliveryStatus;

import java.time.Instant;
import java.util.UUID;

public record DeliveryWrapper(
        UUID deliveryId,
        UUID orderId,
        UUID customerId,
        UUID restaurantId,
        UUID driverId,
        DeliveryStatus status,
        String pickupAddress,
        double pickupLat,
        double pickupLng,
        String dropoffAddress,
        double dropoffLat,
        double dropoffLng,
        double deliveryCharge,
        String deliveryOtp, // Only expose to Customer UI, mask for Driver UI!
        Instant assignedAt,
        Instant pickedUpAt,
        Instant deliveredAt
) {
    public static DeliveryWrapper from(Delivery d, boolean includeOtp) {
        return new DeliveryWrapper(
                d.getId(),
                d.getOrderId(),
                d.getCustomerId(),
                d.getRestaurantId(),
                d.getDriverId(),
                d.getStatus(),
                d.getPickupAddress(),
                d.getPickupLat(),
                d.getPickupLng(),
                d.getDropoffAddress(),
                d.getDropoffLat(),
                d.getDropoffLng(),
                d.getDeliveryCharge(),
                includeOtp ? d.getPickUpOtp() : null,
                d.getAssignedAt(),
                d.getPickedUpAt(),
                d.getDeliveredAt()
        );
    }
}
