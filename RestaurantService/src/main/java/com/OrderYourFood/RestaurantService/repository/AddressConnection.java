package com.OrderYourFood.RestaurantService.repository;

import com.OrderYourFood.RestaurantService.dto.AddressWrapper;
import com.OrderYourFood.RestaurantService.dto.CreateAddressRequest;
import com.OrderYourFood.RestaurantService.dto.UpdateAddressRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@FeignClient("ADDRESS-SERVICE")
public interface AddressConnection {

    @PostMapping("/create")
    public AddressWrapper createAddress(@RequestBody CreateAddressRequest req);

    @PutMapping("/update")
    public AddressWrapper updateAddress(@RequestBody UpdateAddressRequest req);

    @GetMapping("/info/entity/{restaurantId}")
    public List<AddressWrapper> getAllAddress(@PathVariable("requestId") UUID requestId);

    @PostMapping("info/batchById")
    public List<AddressWrapper> getAddressWithIds(@RequestBody List<UUID> ids);

    @GetMapping("/info/{address_id}")
    public AddressWrapper getAddress(@PathVariable("address_id") UUID address_id);

}
