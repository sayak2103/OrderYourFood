package com.OrderYourFood.RestaurantService.service;

import com.OrderYourFood.RestaurantService.dto.*;
import com.OrderYourFood.RestaurantService.entity.*;
import com.OrderYourFood.RestaurantService.exception.InvalidArgumentException;
import com.OrderYourFood.RestaurantService.exception.ResourceNotFoundException;
import com.OrderYourFood.RestaurantService.repository.*;
import com.OrderYourFood.RestaurantService.utils.GeoDistance;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class RestaurantService {
    private final RestaurantRepository restaurantRepository;
    private final FoodItemRepository foodItemRepository;
    private final AddonsRepository addonsRepository;
    private final QtyDetailRepository qtyDetailRepository;
    private final AddressConnection addressConnection;
    private final FoodItemService foodItemService;
    private final AddonsService addonsService;

    public RestaurantService(RestaurantRepository restaurantRepository, FoodItemRepository foodItemRepository, AddonsRepository addonsRepository, QtyDetailRepository qtyDetailRepository, AddressConnection addressConnection, FoodItemService foodItemService, AddonsService addonsService) {
        this.restaurantRepository = restaurantRepository;
        this.foodItemRepository = foodItemRepository;
        this.addonsRepository = addonsRepository;
        this.qtyDetailRepository = qtyDetailRepository;
        this.addressConnection = addressConnection;
        this.foodItemService = foodItemService;
        this.addonsService = addonsService;
    }
    // restaurant section

    @Transactional
    public RestaurantWrapper createRestaurant(UUID userId, CreateRestaurantRequest req){
        // validation
        // creating
        Restaurant restaurant = new Restaurant(
                userId,req.title(),req.subTitle(),req.imageUrl(),req.openTime(), req.closeTime()
        );
        restaurantRepository.saveAndFlush(restaurant);
        AddressWrapper addressWrapper = addressConnection.createAddress(
                new CreateAddressRequest(
                        req.longAddress(),restaurant.getId(), EntityType.RESTAURANT,
                        req.landmark(),req.pincode(),req.district(),req.state(),
                        req.latitude(),req.longitude()
                )
        );
        restaurant.setAddressId(addressWrapper.id());
        restaurantRepository.save(restaurant);
        return RestaurantWrapper.from(restaurant, addressWrapper,-1);
    }

    @Transactional
    public AddressWrapper updateAddress(UUID userId, UpdateRestaurantRequest req){
        Restaurant restaurant = restaurantRepository.lockByUserIdAndId(userId, req.restaurant_id())
                .orElseThrow(
                        ()->new ResourceNotFoundException("Restaurant not found to edit !")
                );
        return addressConnection.updateAddress(
                UpdateAddressRequest.from(req, restaurant.getAddressId())
        );
    }

    @Transactional
    public RestaurantWrapper updateRestaurantDetails(UUID userId, UpdateRestaurantRequest req){
        Restaurant restaurant = restaurantRepository.lockByUserIdAndId(userId, req.restaurant_id())
                .orElseThrow(
                        ()->new ResourceNotFoundException("Restaurant not found to edit !")
                );
        AddressWrapper addressWrapper = addressConnection.updateAddress(
                UpdateAddressRequest.from(req, restaurant.getAddressId())
        );
        restaurant.setOthers(
                req.title(),req.subTitle(),req.imageUrl(),
                req.openTime(),req.closeTime()
        );
        restaurantRepository.save(restaurant);
        return RestaurantWrapper.from(restaurant, addressWrapper, -1);
    }

    @Transactional
    public boolean toggleStatus(UUID userId, UUID restaurantId){
        Restaurant restaurant = restaurantRepository.lockByUserIdAndId(userId, restaurantId)
                .orElseThrow(
                        ()->new ResourceNotFoundException("Restaurant not found to edit !")
                );
        if(!Objects.equals(restaurant.getUserId(),userId))
            throw new InvalidArgumentException("Access denied, Your have to be the admin of this restaurant for this operation.");
        restaurant.toggleStatus();
        return restaurant.isOpen();
    }

    public List<RestaurantWrapper> getMyRestaurantDetails(UUID id) {
        List<Restaurant> restaurants = restaurantRepository.findAllByUserId(id);
        return convertToWrapper(restaurants, -1, -1);
    }

    public RestaurantWrapper getRestaurantInfo(UUID id){
        Restaurant restaurant =  restaurantRepository.findById(id)
                .orElseThrow(
                        ()-> new ResourceNotFoundException("Could not find Restaurant !")
                );
        AddressWrapper addressWrapper = addressConnection.getAddress(restaurant.getAddressId());
        double distance = -1;
        return  RestaurantWrapper.from(restaurant, addressWrapper, distance);
    }

    public List<FoodItemWrapper> getRestaurantMenu(UUID id){
        Restaurant restaurant= restaurantRepository.findById(id)
                .orElseThrow(
                        ()->(new ResourceNotFoundException("Restaurant not Found"))
                );
        return restaurant.getMenu().stream()
                .map(FoodItemWrapper::from)
                .toList();
    }

    public List<RestaurantWrapper> filterRestaurant(FilterRequest req){
        List<Restaurant> restaurants = restaurantRepository.findAllByFilter(
                req.isOpenNow(),
                Math.max(0,req.minRating())
        );
        if(!checkCoordinate(req.lat(),req.lng()))
            throw new InvalidArgumentException("Invalid coordinates");
        List<RestaurantWrapper> restaurantWrappers = convertToWrapper(restaurants, req.lat(), req.lng());
        restaurantWrappers.sort(Comparator.comparingDouble(RestaurantWrapper::distanceInKm));
        return restaurantWrappers;
    }

    public List<RestaurantWrapper> getRestaurantByDistance(double x,double y){
        if(!checkCoordinate(x,y))
            throw new InvalidArgumentException("Invalid coordinates");
        List<Restaurant> restaurants= restaurantRepository.findAllRestaurant();
        List<RestaurantWrapper> restaurantWrappers = convertToWrapper(restaurants, x,y);
        restaurantWrappers.sort((a, b) -> (Double.compare(a.distanceInKm(), b.distanceInKm())));
        return restaurantWrappers;
    }

    public List<AddonsWrapper> getRestaurantAddons(UUID id){
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow();
        return restaurant.getAddonsList().stream()
                .map(AddonsWrapper::from)
                .toList();
    }

    public void validateCartItem(UUID foodItemId, UUID qtyDetailId, List<UUID> addonIds, double groupQuantity){
        FoodItem foodItem = foodItemRepository.findById(foodItemId)
                .orElseThrow(() -> new InvalidArgumentException("foodItem DNE."));
        QtyDetail qtyDetail = qtyDetailRepository.findById(qtyDetailId)
                .orElseThrow(()->new InvalidArgumentException("Qty of FoodItem is Invalid"));
        if(!foodItem.getRestaurant().isOpen())
            throw new InvalidArgumentException("The Restaurant "
                    +foodItem.getRestaurant().getTitle() +
                    " is Closed");
        if(!foodItem.getQtyDetailList().contains(qtyDetail))
            throw new InvalidArgumentException("Qty not available for this foodItem, give a correct qty");
        if(!addonIds.isEmpty()){
            List<Addons> addons = addonsRepository.findAllByIdIn(addonIds);
            UUID rId = foodItem.getRestaurant().getId();
            Set<Restaurant> restaurantSet = new HashSet<>(addons.stream()
                    .map(Addons::getRestaurant)
                    .toList()
            );
            if (restaurantSet.size() > 1)
                throw new InvalidArgumentException("Addons can't be from multiple restaurant");
            List<Restaurant> restaurantSet1 = restaurantSet.stream()
                    .filter((r) ->
                            (Objects.equals(r.getId(),rId))
                    )
                    .toList();
            if (restaurantSet1.isEmpty())
                throw new InvalidArgumentException("FoodItem and addons must be from same restaurant.");
        }
        //
        double qty = qtyDetail.getStockPortionPerUnit()*groupQuantity;
        if(foodItem.getStockAvailable() < qty)
            throw new InvalidArgumentException("Insufficient stock . Only " + foodItem.getStockAvailable() + " available");
    }

    public List<RestaurantWrapper> searchCatalog(String keyword, double lat, double lng) {
        if (!checkCoordinate(lat, lng)) {
            throw new InvalidArgumentException("Invalid coordinates");
        }
        if (keyword == null || keyword.trim().isEmpty()) {
            return getRestaurantByDistance(lat, lng);
        }

        List<Restaurant> matchedRestaurants = restaurantRepository.searchByKeyword(keyword.trim());
        List<RestaurantWrapper> wrappers = convertToWrapper(matchedRestaurants, lat, lng);
        wrappers.sort(Comparator.comparingDouble(RestaurantWrapper::distanceInKm));
        return wrappers;
    }

    public CartItemInfoResponse populateCartItem(CartItemInfoRequest req) {
        validateCartItem(req.foodItemId(), req.qtyDetailId(), req.addonsList(), req.groupQuantity());
        FoodItem foodItem = foodItemRepository.findById(req.foodItemId())
                .orElseThrow();
        QtyDetail qtyDetail = qtyDetailRepository.findById(req.qtyDetailId())
                .orElseThrow();
        List<AddonsWrapper> addonsWrappers;
        if(!req.addonsList().isEmpty())
            addonsWrappers = addonsRepository.findAllById(req.addonsList())
                    .stream()
                    .map(AddonsWrapper::from)
                    .toList();
        else
            addonsWrappers = new ArrayList<>();

        double totalPrice = qtyDetail.getPrice() * req.groupQuantity();
        double addOnPrice = addonsWrappers
                .stream()
                .map(AddonsWrapper::price)
                .map((a)->(a*req.groupQuantity()))
                .reduce(Double::sum)
                .orElse(0.0);
        totalPrice +=addOnPrice;
        double prepTimeMinutes= 10;
        return CartItemInfoResponse.from(req.cartItemId(),foodItem, qtyDetail, addonsWrappers,totalPrice, prepTimeMinutes, req.groupQuantity());
    }

    @Transactional
    public void updateInventoryOnOrder(List<CartItemInfoRequest> request){
        for(CartItemInfoRequest req : request) {
            validateCartItem(req.foodItemId(), req.qtyDetailId(), req.addonsList(), req.groupQuantity());
            //
            FoodItem foodItem = foodItemRepository.lockById(req.foodItemId())
                    .orElseThrow(() -> new InvalidArgumentException("foodItem DNE."));
            QtyDetail qtyDetail = qtyDetailRepository.findById(req.qtyDetailId())
                    .orElseThrow(() -> new InvalidArgumentException("Qty of FoodItem is Invalid"));
            //
            double stock = foodItem.getStockAvailable();
            double qty = qtyDetail.getStockPortionPerUnit() * req.groupQuantity();
            foodItem.setStockAvailable(stock - qty);
        }
    }

    @Transactional
    public void updateInventoryOnCancel(List<CartItemInfoRequest> request){
        for(CartItemInfoRequest req : request) {
            // validateCartItem(req.foodItemId(), req.qtyDetailId(), req.addonsList(), req.groupQuantity());
            //
            FoodItem foodItem = foodItemRepository.lockById(req.foodItemId())
                    .orElseThrow(() -> new InvalidArgumentException("foodItem DNE."));
            QtyDetail qtyDetail = qtyDetailRepository.findById(req.qtyDetailId())
                    .orElseThrow(() -> new InvalidArgumentException("Qty of FoodItem is Invalid"));
            //
            double stock = foodItem.getStockAvailable();
            double qty = qtyDetail.getStockPortionPerUnit() * req.groupQuantity();
            foodItem.setStockAvailable(stock + qty);
        }
    }

    // food Item section

    public FoodItemWrapper getFoodItemDetails(UUID id) {
        FoodItem item = foodItemRepository.findById(id)
                .orElseThrow(
                        ()->(new ResourceNotFoundException("FoodItem Not Found"))
                );
        return FoodItemWrapper.from(item);
    }

    @Transactional
    public FoodItemWrapper createFoodItem(UUID userId, CreateFoodItemRequest req){
        FoodItem item =  foodItemService.addFoodItem(userId, req);
        return FoodItemWrapper.from(item);
    }

    @Transactional
    public FoodItemWrapper updateStock(UUID userId, UUID foodItemId, double newStock){
        FoodItem item = foodItemService.updateStock(userId, foodItemId, newStock);
        return FoodItemWrapper.from(item);
    }

    @Transactional
    public void removeFoodItem(UUID userId, UUID foodItemId){
        foodItemService.removeFoodItem(userId, foodItemId);
    }

    @Transactional
    public QtyDetail addQtyDetail(UUID userId, CreateQtyDetailRequest req){
        return foodItemService.addQtyDetail(userId, req);
    }

    @Transactional
    public void removeQtyDetail(UUID userId, UUID qtyDetailId){
        foodItemService.removeQtyDetail(userId, qtyDetailId);
    }

    // Add on Section

    @Transactional
    public Addons createAddons(UUID userId, CreateAddonsRequest req){
        return addonsService.addAddons(userId, req);
    }

    @Transactional
    public void removeAddons(UUID userId, UUID addonsId){
        addonsService.removeAddons(userId, addonsId);
    }


    private List<RestaurantWrapper> convertToWrapper(List<Restaurant> restaurants, double x, double y){
        List<UUID> addressIds = restaurants.stream()
                .map(Restaurant::getAddressId)
                .distinct()
                .toList();
        List<AddressWrapper> addressResponse = addressConnection.getAddressWithIds(addressIds);
        Map<UUID, AddressWrapper> hash = addressResponse
                .stream()
                .collect(Collectors.toMap(
                        AddressWrapper::id,
                        Function.identity(),
                        (old, replacement) -> old
                ));
        List<RestaurantWrapper> restaurantWrappers = new ArrayList<>(restaurants.stream()
                .map(
                        (restaurant) -> {
                            AddressWrapper addressWrapper = hash.getOrDefault(restaurant.getAddressId(), null);
                            double distance = (addressWrapper == null || x==-1) ? -1 :
                                    GeoDistance.calculateDistanceKm(
                                            x, y, addressWrapper.latitude(), addressWrapper.longitude()
                                    );
                            return RestaurantWrapper.from(restaurant, addressWrapper, distance);
                        }
                ).toList());
        return restaurantWrappers;
    }

    public boolean checkCoordinate(double latitude, double longitude){
        return !(latitude<-90 || latitude>90 || longitude<-180 || longitude > 180);
    }

    public boolean isAdmin(UUID id, UUID restaurantId) {
        return restaurantRepository.findByUserIdAndId(id, restaurantId)
                .isPresent();
    }
}
