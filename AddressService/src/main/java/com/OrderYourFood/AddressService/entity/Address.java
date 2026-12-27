package com.OrderYourFood.AddressService.entity;

import jakarta.persistence.*;
import org.hibernate.validator.constraints.Length;
import org.locationtech.jts.geom.Point;

import java.util.UUID;

@Entity
@Table(name = "addresses")
public class Address extends BaseEntity{

    @Column(nullable = false)
    private UUID entityId;

    @Column(nullable = false)
    @Enumerated(value = EnumType.STRING)
    private EntityType entityType;

    @Column(nullable = true, length = 2000)
    private String longAddress;

    @Column
    private String landmark;

    @Column
    private String pincode;

    @Column
    private String district;

    @Column
    private String state;

    @Column
    private double latitude;

    @Column
    private double longitude;

    protected Address(){
    }

    public UUID getEntityId() {
        return entityId;
    }

    public Address(UUID entityId, EntityType entityType, String longAddress, String landmark, String pincode, String district, String state, double latitude, double longitude) {
        this.entityId = entityId;
        this.entityType = entityType;
        this.longAddress = longAddress;
        this.landmark = landmark;
        this.pincode = pincode;
        this.district = district;
        this.state = state;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public void setEntityId(UUID entityId) {
        this.entityId = entityId;
    }

    public EntityType getEntityType() {
        return entityType;
    }

    public void setEntityType(EntityType entityType) {
        this.entityType = entityType;
    }

    public String getLongAddress() {
        return longAddress;
    }

    public void setLongAddress(String longAddress) {
        this.longAddress = longAddress;
    }

    public String getLandmark() {
        return landmark;
    }

    public void setLandmark(String landmark) {
        this.landmark = landmark;
    }

    public String getPincode() {
        return pincode;
    }

    public void setPincode(String pincode) {
        this.pincode = pincode;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }
}
