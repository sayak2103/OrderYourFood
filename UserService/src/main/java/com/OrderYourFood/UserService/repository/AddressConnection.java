package com.OrderYourFood.UserService.repository;

import com.OrderYourFood.UserService.dto.AddressWrapper;
import com.OrderYourFood.UserService.dto.CreateAddressRequest;
import com.OrderYourFood.UserService.dto.UpdateAddressRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@FeignClient(name = "ADDRESS-SERVICE", path = "/address")
public interface AddressConnection {

    @PostMapping("/create")
    public AddressWrapper createAddress(@RequestBody CreateAddressRequest req);

    @PutMapping("/update")
    public AddressWrapper updateAddress(@RequestBody UpdateAddressRequest req);

    @GetMapping("/info/entity/{userId}")
    public List<AddressWrapper> getAllAddress(@PathVariable("userId") UUID userId);

    @PostMapping("/info/batchById")
    public List<AddressWrapper> getAddressWithIds(@RequestBody List<UUID> ids);

    @GetMapping("/info/{address_id}")
    public Optional<AddressWrapper> getAddress(@PathVariable("address_id") UUID address_id);

    @DeleteMapping("/delete/{id}")
    public AddressWrapper deleteAddress(@PathVariable("id") UUID addressId);
}
