package com.OrderYourFood.Gateway.dto;

import com.OrderYourFood.Gateway.entity.UserRole;

import java.util.UUID;

public record UserWrapper(UUID id, String name, String email,
                          UserRole userRole, boolean isLocationEnabled,
                          String password, UUID defaultAddressId
                          ) {

}
