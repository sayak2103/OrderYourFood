package com.OrderYourFood.RestaurantService.controller;

import com.OrderYourFood.RestaurantService.dto.*;
import com.OrderYourFood.RestaurantService.entity.Addons;
import com.OrderYourFood.RestaurantService.entity.FoodItem;
import com.OrderYourFood.RestaurantService.entity.QtyDetail;
import com.OrderYourFood.RestaurantService.exception.InvalidArgumentException;
import com.OrderYourFood.RestaurantService.repository.AddressConnection;
import com.OrderYourFood.RestaurantService.security.AuthenticatedUser;
import com.OrderYourFood.RestaurantService.service.RestaurantService;
import jakarta.ws.rs.Path;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/restaurant")
public class RestaurantController {

    private final RestaurantService restaurantService;
    private final AddressConnection addressConnection;

    public RestaurantController(RestaurantService restaurantService, AddressConnection addressConnection) {
        this.restaurantService = restaurantService;
        this.addressConnection = addressConnection;
    }
    @GetMapping("/info/feed")
    public List<RestaurantWrapper> getRestaurantFeed(
            @RequestParam("lat") double lat,
            @RequestParam("lon") double lon,
            @RequestParam(value = "isOpenNow", required = false) Boolean isOpenNow,
            @RequestParam(value = "minRating", defaultValue = "0.0") double minRating) {
        FilterRequest req = new FilterRequest(lat, lon, 0, 50,  isOpenNow, null);
        return restaurantService.filterRestaurant(req);
    }

    @GetMapping("/info/search")
    public List<RestaurantWrapper> searchCatalog(
            @RequestParam("q") String keyword,
            @RequestParam("lat") double lat,
            @RequestParam("lon") double lon) {
        return restaurantService.searchCatalog(keyword, lat, lon);
    }

    @GetMapping("/info/nearby")
    public List<RestaurantWrapper> getNearbyRestaurantInfo(
            @RequestHeader(value = "X-User-Lat", required = false) Double lat,
            @RequestHeader(value = "X-User-Lon", required = false) Double lon) {
        if (lat != null && lon != null) {
            return restaurantService.getRestaurantByDistance(lat, lon);
        }
        throw new InvalidArgumentException(
                "Either addressId or valid location headers must be provided."
        );
    }

    @GetMapping("/info/nearby/{addressId}")
    public List<RestaurantWrapper> getNearbyRestaurantInfo(
            @PathVariable("addressId") UUID addressId) {
        if (addressId != null) {
            AddressWrapper addressWrapper = addressConnection.getAddress(addressId);
            return restaurantService.getRestaurantByDistance(
                    addressWrapper.latitude(), addressWrapper.longitude()
            );
        }
        throw new InvalidArgumentException(
                "Either addressId or valid location headers must be provided."
        );
    }


    @GetMapping("/info/menu/{id}")
    public List<FoodItemWrapper> getRestaurantMenu(
            @AuthenticationPrincipal AuthenticatedUser auth, @PathVariable("id") UUID id){
        return restaurantService.getRestaurantMenu(id);
    }

    @GetMapping("/info/fooditem/{id}")
    public FoodItemWrapper getFoodItemInfo(@PathVariable("id") UUID id){
        return restaurantService.getFoodItemDetails(id);
    }

    @GetMapping("/info/addons/{id}")
    public List<AddonsWrapper> getRestaurantAddons(@PathVariable("id") UUID id){
        return restaurantService.getRestaurantAddons(id);
    }


    @GetMapping("/info/{id}")
    public RestaurantWrapper getRestaurantInfo(@PathVariable("id") UUID id){
        return restaurantService.getRestaurantInfo(id);
    }

    @PostMapping("/cartitem")
    public List<CartItemInfoResponse> getCartItemInfo(@RequestBody List<CartItemInfoRequest> req){
        return req.stream()
                .map(
                        restaurantService::populateCartItem
                )
                .toList();
    }

    @PostMapping("/cartitem/validate")
    public boolean validateCartItem(@RequestBody CartItemInfoRequest req){
        restaurantService.validateCartItem(req.foodItemId(), req.qtyDetailId(), req.addonsList(), req.groupQuantity());
        return true;
    }

    @PutMapping("/checkout")
    public void updateInventoryOnOrder(@RequestBody List<CartItemInfoRequest> req){
        restaurantService.updateInventoryOnOrder(req);
    }


    @PutMapping("/ordercancel")
    public void updateInventoryOnCancel(@RequestBody List<CartItemInfoRequest> req){
        restaurantService.updateInventoryOnCancel(req);
    }

    // Restaurant Section
    @GetMapping("/myrestaurants")
    @PreAuthorize("hasRole('RESTAURANT_ADMIN')")
    public List<RestaurantWrapper> getMyRestaurants(
            @AuthenticationPrincipal AuthenticatedUser auth
    ){
        return restaurantService.getMyRestaurantDetails(auth.id());
    }

    @GetMapping("/isAdmin/{restaurantId}")
    public boolean isRestuarantAdmin(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @PathVariable("restaurantId") UUID restaurantId
    ){
        return restaurantService.isAdmin(auth.id(), restaurantId);
    }

    @PutMapping("/togglestatus/{restaurantId}")
    public boolean closeRestaurant(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @PathVariable("restaurantId") UUID restaurantId
    ){
        return restaurantService.toggleStatus(auth.id(), restaurantId);
    }

    @PostMapping("")
    @PreAuthorize("hasRole('RESTAURANT_ADMIN')")
    public RestaurantWrapper createRestaurant(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @RequestBody CreateRestaurantRequest req){
        return restaurantService.createRestaurant(auth.id() ,req);
    }

    @PutMapping("/detail")
    @PreAuthorize("hasRole('RESTAURANT_ADMIN')")
    public RestaurantWrapper updateRestaurantDetail(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @RequestBody UpdateRestaurantRequest req){
        return restaurantService.updateRestaurantDetails(auth.id() ,req);
    }

    @PutMapping("/address")
    @PreAuthorize("hasRole('RESTAURANT_ADMIN')")
    public AddressWrapper updateRestaurantAddress(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @RequestBody UpdateRestaurantRequest req){
        return restaurantService.updateAddress(auth.id() , req);
    }

    // QtyDetail Section
    @PostMapping("/qtydetail")
    @PreAuthorize("hasRole('RESTAURANT_ADMIN')")
    public ResponseEntity<?> addQtyDetail(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @RequestBody CreateQtyDetailRequest req){
        QtyDetail qtyDetail = restaurantService.addQtyDetail(auth.id() , req);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(QtyDetailWrapper.from(qtyDetail));
    }

    @DeleteMapping("/qtydetail/{id}")
    @PreAuthorize("hasRole('RESTAURANT_ADMIN')")
    public ResponseEntity<?> deleteQtyDetail(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @PathVariable("id") UUID id){
        restaurantService.removeQtyDetail(auth.id() , id);
        return ResponseEntity.status(HttpStatus.OK).body("QtyDetail removed");
    }

    // FoodItem section
    @PostMapping("/fooditem")
    @PreAuthorize("hasRole('RESTAURANT_ADMIN')")
    public ResponseEntity<?> addFoodItem(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @RequestBody CreateFoodItemRequest req){
        FoodItemWrapper foodItem = restaurantService.createFoodItem(auth.id() , req);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(foodItem);
    }

    @DeleteMapping("/fooditem/{id}")
    @PreAuthorize("hasRole('RESTAURANT_ADMIN')")
    public ResponseEntity<?> deleteFoodItem(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @PathVariable("id") UUID id){
        restaurantService.removeFoodItem(auth.id() , id);
        return ResponseEntity.status(HttpStatus.OK).body("FoodItem removed");
    }

    @PutMapping("/foodItem/updatestock/{id}")
    @PreAuthorize("hasRole('RESTAURANT_ADMIN')")
    public ResponseEntity<?> restockItem(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @PathVariable("id") UUID foodItemId,
            @RequestBody double newStock
    ){
        FoodItemWrapper item = restaurantService.updateStock(auth.id(), foodItemId, newStock);
        return  ResponseEntity
                .status(HttpStatus.OK)
                .body(item);
    }

    // Addons section
    @PostMapping("/addons")
    @PreAuthorize("hasRole('RESTAURANT_ADMIN')")
    public ResponseEntity<?> addAddons(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @RequestBody CreateAddonsRequest req){
        Addons addons = restaurantService.createAddons(auth.id() , req);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(AddonsWrapper.from(addons));
    }

    @DeleteMapping("/addons/{id}")
    @PreAuthorize("hasRole('RESTAURANT_ADMIN')")
    public ResponseEntity<?> deleteAddons(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @PathVariable("id") UUID id){
        restaurantService.removeAddons(auth.id() , id);
        return ResponseEntity.status(HttpStatus.OK).body("Addons removed");
    }

}
