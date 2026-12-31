package com.OrderYourFood.RestaurantService.dto;

import java.util.List;
import java.util.UUID;

public record CartItemInfoRequest(UUID cartItemId, UUID foodItemId, UUID qtyDetailId, List<UUID> addonsList,
                                  double groupQuantity ) {
}
