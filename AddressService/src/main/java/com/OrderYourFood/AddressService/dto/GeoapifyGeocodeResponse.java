package com.OrderYourFood.AddressService.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record GeoapifyGeocodeResponse(String type, List<Feature> features) {
    public record Feature(String type, AddressProperties properties) {}

    public record AddressProperties(
            String formatted,
            @JsonProperty("address_line1") String addressLine1,
            @JsonProperty("address_line2") String addressLine2,
            String street,
            String housenumber,
            String suburb,
            String district,
            String city,
            String county,
            String state,
            String postcode,
            String country,
            @JsonProperty("country_code") String countryCode,
            double lat,
            double lon
    ) {}
}
