package com.OrderYourFood.UserService.dto;


import java.util.List;

public record CreateUserRequest(
        String name, String email,String phoneNumber, String password, String role,
        Boolean isLocationEnabled, List<AddressDetails> addressList
        ) {
}
