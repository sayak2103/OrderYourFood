package com.OrderYourFood.CartService.dto;

import java.util.UUID;

public record AddToCartRequest (UUID foodItemId, UUID qtyDetailId){
}
