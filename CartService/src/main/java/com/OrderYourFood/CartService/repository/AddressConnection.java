package com.OrderYourFood.CartService.repository;

import com.OrderYourFood.CartService.dto.CartResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.UUID;

@FeignClient("ADDRESS-SERVICE")
public interface AddressConnection {



    @GetMapping("/delivery/distanceeta/id")
    public CartResponse.DeliveryInfo calculateDistanceAndETA(
            @RequestParam(name = "restaurantAddressId", required = true) UUID restaurantAddressId,
            @RequestParam("customerAddressId") UUID customerAddressId);

    @GetMapping("/delivery/distanceeta/latlon")
    public CartResponse.DeliveryInfo calculateDistanceAndETAByCoords(
            @RequestParam(name = "restaurantAddressId", required = true) UUID restaurantAddressId,
            @RequestParam("lat") double lat,
            @RequestParam("lon") double lon);

}

