package com.OrderYourFood.AddressService.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }

    public int getStatusCode(){
        return 509;
    }

}
