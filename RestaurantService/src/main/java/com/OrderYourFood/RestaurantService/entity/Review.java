package com.OrderYourFood.RestaurantService.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;

import java.util.UUID;

@Entity
@Table(name = "reviews")
public class Review extends BaseEntity {

    @Column
    @DecimalMin("0.0")
    @DecimalMax("5.0")
    private double rating;

    @Column(length = 500)
    private String comment;

    @Column(nullable = false)
    private UUID reviewFor; // entityId

    @Column(nullable = false)
    private UUID orderId; // order against which this review is given

    @Column(nullable = false)
    @Enumerated(value = EnumType.STRING)
    private EntityType entityType;

    public Review(double rating, String comment, UUID reviewFor, EntityType entityType) {
        this.rating = rating;
        this.comment = comment;
        this.reviewFor = reviewFor;
        this.entityType = entityType;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public UUID getReviewFor() {
        return reviewFor;
    }

    public void setReviewFor(UUID reviewFor) {
        this.reviewFor = reviewFor;
    }

    public EntityType getEntityType() {
        return entityType;
    }

    public void setEntityType(EntityType entityType) {
        this.entityType = entityType;
    }
}
