package com.OrderYourFood.Gateway.dto;

public record TokenResponse(String accessToken, String tokenType,
                            long expireInSeconds, String refreshToken) {
}
