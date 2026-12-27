package com.OrderYourFood.NotificationService.security;

import java.util.UUID;

public record AuthenticatedUser(UUID id, String email, String role,boolean isLocationEnabled,  UUID defaultAddressId) implements java.security.Principal  {
    @Override
    public String getName(){
        return email;
    }
}