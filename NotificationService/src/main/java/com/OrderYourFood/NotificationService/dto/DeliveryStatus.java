package com.OrderYourFood.NotificationService.dto;

public enum DeliveryStatus {
    SEARCHING_DRIVER,   // Top-10 cascade in progress
    ASSIGNED,           // Driver accepted (or 10th driver force-assigned)
    ARRIVED_AT_RESTAURANT,
    PICKED_UP,          // Order is out for delivery
    DELIVERED,          // OTP verified, order completed
    CANCELLED           // Cancelled before pickup
}

