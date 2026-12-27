package com.OrderYourFood.UserService.dto;

public record UpdateProfileRequest(String name,String email, String phoneNumber, String avatarUrl) {
}
