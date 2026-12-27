package com.OrderYourFood.AddressService.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record GeoapifyRouteResponse(String type, List<Feature> features) {
    public record Feature(String type, RouteProperties properties) {}

    public record RouteProperties(
            String mode,
            String units,
            double distance, // Total distance in meters
            @JsonProperty("distance_units") String distanceUnits,
            double time      // Total travel time in seconds
    ) {}
}
