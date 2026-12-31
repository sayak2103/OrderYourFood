package com.OrderYourFood.UserService.dto;

import com.OrderYourFood.UserService.entity.User;
import com.OrderYourFood.UserService.entity.UserRole;

import java.util.UUID;

public record UserWrapper(UUID id, String name, String email,
                          UserRole userRole, boolean isLocationEnabled,
                          String password, UUID defaultAddressId, String phoneNumber
                          ) {
    public static UserWrapper from(User user, boolean includePassword){
        return new UserWrapper(user.getId(),
                user.getName(),user.getEmail(),user.getUserRole(),
                user.isLocationEnabled(), (includePassword)? user.getPassword() : null,
                user.getDefaultAddress(), user.getPhoneNumber()
        );
    }
}
