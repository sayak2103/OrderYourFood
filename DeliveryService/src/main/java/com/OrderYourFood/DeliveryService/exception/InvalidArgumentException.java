package com.OrderYourFood.DeliveryService.exception;

public class InvalidArgumentException extends RuntimeException {
    public InvalidArgumentException(String message) {
        super(message);
    }

    public int getStatusCode(){
        return 409;
    }
}
