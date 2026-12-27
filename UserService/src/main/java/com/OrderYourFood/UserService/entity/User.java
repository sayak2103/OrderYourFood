package com.OrderYourFood.UserService.entity;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "users",uniqueConstraints = {
        @UniqueConstraint(name = "uk_emailRole", columnNames = {
                "email","user_role"
        })
})
public class User extends BaseEntity{

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String phoneNumber;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private UserRole userRole;

    @Column
    private boolean locationEnabled;

    @Column(nullable = true)
    private UUID defaultAddress;

    public User(String name, String email, String password, UserRole userRole, boolean isLocationEnabled, String phoneNumber) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.userRole = userRole;
        this.locationEnabled = isLocationEnabled;
        this.phoneNumber = phoneNumber;
    }

    public User(){

    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public UUID getDefaultAddress() {
        return defaultAddress;
    }

    public void setDefaultAddress(UUID defaultAddress) {
        this.defaultAddress = defaultAddress;
    }

    public boolean isLocationEnabled() {
        return locationEnabled;
    }

    public void setLocationEnabled(boolean locationEnabled) {
        this.locationEnabled = locationEnabled;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public UserRole getUserRole() {
        return userRole;
    }

    public void setUserRole(UserRole userRole) {
        this.userRole = userRole;
    }
}
