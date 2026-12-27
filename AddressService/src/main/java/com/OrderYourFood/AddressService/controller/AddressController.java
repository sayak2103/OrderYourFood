package com.OrderYourFood.AddressService.controller;

import com.OrderYourFood.AddressService.dto.*;
import com.OrderYourFood.AddressService.entity.Address;
import com.OrderYourFood.AddressService.service.AddressService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
public class AddressController {
    private final AddressService addressService;


    public AddressController(AddressService addressService) {
        this.addressService = addressService;
    }

    @PostMapping("/create")
    public AddressResponse createAddress(@RequestBody CreateAddressRequest req){
        Address address =  addressService.createAddress(req);
        return AddressResponse.from(address);
    }

    @PutMapping("/update")
    public AddressResponse updateAddress(@RequestBody UpdateAddressRequest req){
        Address address = addressService.updateAddress(req);
        return AddressResponse.from(address);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteAddress(@PathVariable("id") UUID id){
        addressService.deleteAddress(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @GetMapping("/info/entity/{entityId}")
    public List<AddressResponse> getAddressInfoEntity(@PathVariable("entityId") UUID entityId){
        return addressService.getAddressInfoEntity(entityId)
                .stream()
                .map(AddressResponse::from)
                .toList();
    }

    @PostMapping("/info/batchById")
    public List<AddressResponse> getAddressInfo(@RequestBody List<UUID> ids){
        List<Address> addresses = addressService.getBatchAddressInfo(ids);
        return addresses.stream().map(AddressResponse::from).toList();
    }

    @GetMapping("/info/{id}")
    public AddressResponse getAddressInfo(@PathVariable("id") UUID id){
        Address address =  addressService.getAddressInfo(id);
        return AddressResponse.from(address);
    }

    @GetMapping("/geocode/reverse")
    public GeoapifyGeocodeResponse.AddressProperties reverseGeocode(
            @RequestParam("lat") double lat,
            @RequestParam("lon") double lon) {
        return addressService.getReverseGeocode(lat, lon);
    }

    @GetMapping("/delivery/distanceeta/id")
    public DeliveryInfo calculateDistanceAndETA(
            @RequestParam(name = "restaurantAddressId", required = true) UUID restaurantAddressId,
            @RequestParam("customerAddressId") UUID customerAddressId) {
        return addressService.calculateDistanceAndETA(restaurantAddressId, customerAddressId);
    }

    @GetMapping("/delivery/distanceeta/latlon")
    public DeliveryInfo calculateDistanceAndETAByCoords(
            @RequestParam(name = "restaurantAddressId", required = true) UUID restaurantAddressId,
            @RequestParam("lat") double lat,
            @RequestParam("lon") double lon) {
        return addressService.calculateDistanceAndETA(restaurantAddressId, lat, lon);
    }

    @GetMapping("/delivery/possible/{restaurantAddressId}")
    public boolean isDeliveryPossible(
            @PathVariable("restaurantAddressId") UUID restaurantAddressId,
            @RequestParam("lat") double lat,
            @RequestParam("lon") double lon) {
        return addressService.isDeliveryAvailable(restaurantAddressId, lat, lon);
    }


}
