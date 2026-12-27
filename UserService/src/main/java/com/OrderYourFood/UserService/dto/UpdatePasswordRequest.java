package com.OrderYourFood.UserService.dto;

public record UpdatePasswordRequest(String oldPassword, String newPassword) {
}
