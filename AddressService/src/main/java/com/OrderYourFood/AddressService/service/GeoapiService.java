package com.OrderYourFood.AddressService.service;

import com.OrderYourFood.AddressService.dto.GeoapifyGeocodeResponse;
import com.OrderYourFood.AddressService.dto.GeoapifyRouteResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class GeoapiService {

    private final RestClient restClient;
    private final String apiKey;

    public GeoapiService(
            RestClient geoapifyRestClient,
            @Value("${geoapify.api_key}") String apiKey) {
        this.restClient = geoapifyRestClient;
        this.apiKey = apiKey;
    }

    public record LatLon(double lat, double lon) {
        public String toWaypointParam() {
            return lat + "," + lon;
        }
    }

    public Optional<GeoapifyGeocodeResponse.AddressProperties> reverseGeocode(double lat, double lon) {
        GeoapifyGeocodeResponse response = restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/geocode/reverse")
                        .queryParam("lat", lat)
                        .queryParam("lon", lon)
                        .queryParam("limit", 1)
                        .queryParam("lang", "en")
                        .queryParam("format", "geojson")
                        .queryParam("apiKey", apiKey)
                        .build())
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, (req, res) -> {
                    throw new RuntimeException("Geoapify client error: " + res.getStatusCode());
                })
                .onStatus(HttpStatusCode::is5xxServerError, (req, res) -> {
                    throw new RuntimeException("Geoapify server error: " + res.getStatusCode());
                })
                .body(GeoapifyGeocodeResponse.class);

        if (response == null || response.features() == null || response.features().isEmpty()) {
            return Optional.empty();
        }

        return Optional.ofNullable(response.features().getFirst().properties());
    }

    public Optional<GeoapifyRouteResponse.Feature> getOptimizedRoute(List<LatLon> waypoints) {
        if (waypoints == null || waypoints.size() < 2) {
            throw new IllegalArgumentException("At least two waypoints (origin and destination) are required.");
        }

        String formattedWaypoints = waypoints.stream()
                .map(LatLon::toWaypointParam)
                .collect(Collectors.joining("|"));

        GeoapifyRouteResponse response = restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/routing")
                        .queryParam("waypoints", formattedWaypoints)
                        .queryParam("mode", "drive")
                        .queryParam("intermediate_waypoint_mode", "stopover")
                        .queryParam("optimize_stops", true)
                        .queryParam("type", "balanced")
                        .queryParam("units", "metric")
                        .queryParam("lang", "en")
                        .queryParam("avoid", "tolls:1|ferries")
                        .queryParam("details", "instruction_details")
                        .queryParam("traffic", "free_flow")
                        .queryParam("max_speed", 80)
                        .queryParam("format", "geojson")
                        .queryParam("apiKey", apiKey)
                        .build())
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, (req, res) -> {
                    throw new RuntimeException("Geoapify routing client error: " + res.getStatusCode());
                })
                .onStatus(HttpStatusCode::is5xxServerError, (req, res) -> {
                    throw new RuntimeException("Geoapify routing server error: " + res.getStatusCode());
                })
                .body(GeoapifyRouteResponse.class);

        if (response == null || response.features() == null || response.features().isEmpty()) {
            return Optional.empty();
        }

        // Returns the first GeoJSON Feature containing routeProperties (distance, time, legs) and geometry
        return Optional.of(response.features().getFirst());
    }
}
