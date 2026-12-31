package com.OrderYourFood.CartService.service;

import com.OrderYourFood.CartService.dto.*;
import com.OrderYourFood.CartService.entity.CartItem;
import com.OrderYourFood.CartService.entity.CartItemStatus;
import com.OrderYourFood.CartService.exception.InvalidArgumentException;
import com.OrderYourFood.CartService.exception.ResourceNotFoundException;
import com.OrderYourFood.CartService.repository.*;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class CartItemService {

    private final CartItemRepository cartItemRepository;
    private final RestaurantConnection restaurantConnection;
    private final OrderConnection orderConnection;
    private final PaymentConnection paymentConnection;
    private final AddressConnection addressConnection;

    public CartItemService(CartItemRepository cartItemRepository, RestaurantConnection restaurantConnection, OrderConnection orderConnection, PaymentConnection paymentConnection, AddressConnection addressConnection) {
        this.cartItemRepository = cartItemRepository;
        this.restaurantConnection = restaurantConnection;
        this.orderConnection = orderConnection;
        this.paymentConnection = paymentConnection;
        this.addressConnection = addressConnection;
    }

    public CartItem addToCart(UUID userId, AddToCartRequest req){
        restaurantConnection.validateCartItem(CartItemInfoRequest.from(req));
        return cartItemRepository.save(
                new CartItem(userId, req.foodItemId(), req.qtyDetailId())
        );
    }

    @Transactional
    public CartItem deleteFromCart(UUID userId, UUID cartItemId){
        CartItem cartItem = cartItemRepository.lockByIdAndUserId(cartItemId, userId)
                .orElseThrow(
                        ()->(new ResourceNotFoundException("Could not find CartItem to delete"))
                );
        cartItemRepository.delete(cartItem);
        return cartItem;
    }

    @Transactional
    public boolean addAddons(UUID userId, UUID cartItemId, UUID addOnId){
        CartItem cartItem = cartItemRepository.lockByIdAndUserId(cartItemId, userId)
                .orElseThrow(
                        ()->(new ResourceNotFoundException("Could not fins CartItem !"))
                );
        Set<UUID> newAddonsList = new HashSet<>(cartItem.getAddonList());
        newAddonsList.add(addOnId);
        restaurantConnection.validateCartItem(
                new CartItemInfoRequest(null, cartItem.getFoodItemId(), cartItem.getQtyDetailId(),
                        newAddonsList.stream().toList(),
                        cartItem.getGroupQuantity()
                )
        );
        cartItem.addAddon(addOnId);
        return true;
    }

    @Transactional
    public CartItem moveToSavelater(UUID userId, UUID cartItemId){
        CartItem cartItem = cartItemRepository.lockByIdAndUserId(cartItemId, userId)
                .orElseThrow(
                        ()->(new ResourceNotFoundException("Could not fins CartItem !"))
                );
        cartItem.setCartItemStatus(CartItemStatus.SAVED_FOR_LATER);
        cartItemRepository.save(cartItem);
        return cartItem;
    }

    public List<CartItem> getSavedForLaterItems(UUID userId){
        return cartItemRepository.findAllByUserIdAndCartItemStatus(userId, CartItemStatus.SAVED_FOR_LATER);
    }

    @Transactional
    public CartItem moveToActive(UUID userId, UUID cartItemId){
        CartItem cartItem = cartItemRepository.lockByIdAndUserId(cartItemId, userId)
                .orElseThrow(
                        ()->(new ResourceNotFoundException("Could not fins CartItem !"))
                );
        cartItem.setCartItemStatus(CartItemStatus.ACTIVE);
        cartItemRepository.save(cartItem);
        return cartItem;
    }

    @Transactional
    public boolean removeAddons(UUID userId, UUID cartItemId, UUID addOnId){
        CartItem cartItem = cartItemRepository.lockByIdAndUserId(cartItemId, userId)
                .orElseThrow(
                        ()->(new ResourceNotFoundException("Could not fins CartItem !"))
                );
        cartItem.removeAddon(addOnId);
        return true;
    }

    @Transactional
    public CartItem setQuantity(UUID userId, UUID cartItemId, boolean isdelta, int q){
        CartItem cartItem = cartItemRepository.lockByIdAndUserId(cartItemId, userId)
                .orElseThrow(
                        ()->new ResourceNotFoundException("CartItem Not found")
                );
        int newQty = cartItem.getGroupQuantity();
        if(isdelta){
            newQty += q;
        }
        else
            newQty = q;

        if (newQty < 0) {
            throw new InvalidArgumentException("Quantity cannot be negative");
        }
        if (newQty == 0) {
            cartItemRepository.delete(cartItem);
            cartItem.setGroupQuantity(0);
            return cartItem;
        }

        restaurantConnection.validateCartItem(
                new CartItemInfoRequest(
                        cartItemId,
                        cartItem.getFoodItemId(),
                        cartItem.getQtyDetailId(),
                        new ArrayList<>(cartItem.getAddonList()),
                        newQty
                )
        );
        cartItem.setGroupQuantity(newQty);
        return cartItemRepository.save(cartItem);
    }

    @Transactional
    public CartItem setNote(UUID userId, UUID cartItemid, String note){
        CartItem cartItem = cartItemRepository.lockByIdAndUserId(cartItemid, userId)
                .orElseThrow(
                        ()->new ResourceNotFoundException("CartItem Not found")
                );
        cartItem.setNote(note);
        cartItemRepository.save(cartItem);
        return cartItem;
    }

    public List<CartItemInfoResponse> getCartInfo(UUID userId){
        List<CartItem> cart  = cartItemRepository.findAllByUserIdAndCartItemStatus(
                userId,CartItemStatus.ACTIVE
        );
        if(cart.isEmpty())
            throw new InvalidArgumentException("The cart is empty");
        return restaurantConnection.getCartItemInfo(
                cart.stream()
                        .map(CartItemInfoRequest::from)
                        .toList()
        );
    }

    public CartResponse getCompleteCartDetails(List<CartItemInfoResponse> res){
        double total = 0;
        double prepTime = 0;
        for(CartItemInfoResponse c : res){
            total += c.totalPrice();
            prepTime = Math.max(prepTime, c.prepTime());
        }
        return new CartResponse(res, total, prepTime,null);
    }

    public List<CartResponse> getCheckoutInfo(UUID id, double latitude, double longitude, UUID addressId) {
        List<CartItemInfoResponse> items = getCartInfo(id);
        if(items.isEmpty())
            throw new InvalidArgumentException("The cart is empty");
        Set<UUID> restaurants = items.stream()
                .map(CartItemInfoResponse::restaurantId)
                .collect(Collectors.toSet());
        //
        List<CartResponse> ans = new ArrayList<>();
        restaurants.forEach((rId) ->
                {
                    List<CartItemInfoResponse> orders1 = items.stream()
                            .filter((a)->(
                                    Objects.equals(a.restaurantId(), rId)
                            ))
                            .toList();
                    CartResponse.DeliveryInfo deliveryInfo;
                    RestaurantWrapper restaurant = restaurantConnection.getRestaurantInfo(rId);
                    if(latitude==-1 || longitude==-1) {
                        deliveryInfo = addressConnection.calculateDistanceAndETA(
                                restaurant.addressWrapper().id(), addressId
                        );
                    }
                    else {
                        deliveryInfo = addressConnection.calculateDistanceAndETAByCoords(
                                restaurant.addressWrapper().id(),
                                latitude, longitude
                        );
                    }
                    CartResponse res = CartResponse.from(
                            orders1,
                            deliveryInfo
                    );
                    ans.add(res);
                }
        );
        return ans;
    }


    @Transactional
    public long clearCart(UUID userId){
        List<CartItem> items = cartItemRepository.findAllByUserIdAndCartItemStatus(userId, CartItemStatus.ACTIVE);
        long size = items.size();
        cartItemRepository.deleteAll(items);
        return size;
    }

    @Transactional
    public PaymentWrapper checkout(UUID userId, UUID idempotencyKey, double latitude, double longitude, UUID addressId){
        //1. valdate tje idempotency key
        PaymentWrapper repeatPayment = paymentConnection.getByIdempotencyKey(idempotencyKey)
                .orElse(null);
        if(repeatPayment!=null){
            return repeatPayment;
        }
        //
        // 2. update teh inventory using the restaurant connection
        CartResponse cart = getCompleteCartDetails(getCartInfo(userId));
        //
        List<CartItemInfoRequest> requests = cart.cartItemInfoResponseList()
                .stream()
                .map(
                        (r) -> {
                            return new CartItemInfoRequest(
                                    r.cartItemId(),
                                    r.foodItemId(),
                                    r.qtyDetailId(),
                                    r.addonsList().stream()
                                            .map(AddonsWrapper::id)
                                            .toList(),
                                    r.groupQuantity()
                            );
                        }
                )
                .toList();
        restaurantConnection.updateInventoryOnOrder(requests);
        //
        Set<UUID> restaurants = cart.cartItemInfoResponseList().stream()
                .map(CartItemInfoResponse::restaurantId)
                .collect(Collectors.toSet());
        //


        // 3. create new order (status PROCESSING)
        List<OrderWrapper> orders = new ArrayList<>();
        double deliveryCharge = 0.0;
        for(UUID rId : restaurants) {
            List<CartItemInfoResponse> orders1 = cart.cartItemInfoResponseList().stream()
                        .filter((a)->(
                                        Objects.equals(a.restaurantId(), rId)
                        ))
                        .toList();
            CartResponse.DeliveryInfo deliveryInfo;
            RestaurantWrapper restaurant = restaurantConnection.getRestaurantInfo(rId);
            if(latitude==-1 || longitude==-1)
                deliveryInfo = addressConnection.calculateDistanceAndETA(
                        restaurant.addressWrapper().id(),
                        addressId
                );
            else
                deliveryInfo = addressConnection.calculateDistanceAndETAByCoords(
                        restaurant.addressWrapper().id(),
                        latitude, longitude
                );
            deliveryCharge += deliveryInfo.deliveryCharge();
            CartResponse cart1 = CartResponse.from(
                    orders1,
                    deliveryInfo
            );
            UUID orderIdempotenceKey = UUID.nameUUIDFromBytes((idempotencyKey + ":" + rId).getBytes());
            orders.add(
                    orderConnection.placeOrder(cart1, orderIdempotenceKey)
            );
        }
        //

        PaymentWrapper repeatPayment1 = paymentConnection.getByIdempotencyKey(idempotencyKey)
                .orElse(null);
        if(repeatPayment1!=null){
            return repeatPayment1;
        }
        //4. create a new payment ( with idempotency key)
        PaymentWrapper paymentWrapper = paymentConnection.initiatePayment(
                new PaymentRequest(userId,
                        orders.stream().map(OrderWrapper::orderId).toList(),
                        cart.cartPrice()+deliveryCharge,
                        idempotencyKey
                )
        );

        clearCart(userId);
        return paymentWrapper;
    }

    private CartResponse.DeliveryInfo resolveDeliveryInfo(UUID restaurantAddressId, double latitude, double longitude, UUID addressId) {
        if (latitude == -1.0 || longitude == -1.0) {
            if (addressId == null) {
                throw new InvalidArgumentException("Please select a delivery address or enable live location");
            }
            return addressConnection.calculateDistanceAndETA(restaurantAddressId, addressId);
        }
        return addressConnection.calculateDistanceAndETAByCoords(restaurantAddressId, latitude, longitude);
    }

}
