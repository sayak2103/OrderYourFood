package com.OrderYourFood.UserService.dto;

import java.time.Instant;

public record ApiError(Instant timeStamp, int status, String err, String msg, String path) {

}
