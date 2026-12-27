package com.OrderYourFood.CartService.controller;

import com.OrderYourFood.CartService.dto.AddToCartRequest;
import com.OrderYourFood.CartService.dto.CartResponse;
import com.OrderYourFood.CartService.dto.PaymentWrapper;
import com.OrderYourFood.CartService.entity.CartItem;
import com.OrderYourFood.CartService.security.AuthenticatedUser;
import com.OrderYourFood.CartService.service.CartItemService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/cart")
public class CartController {
    private final CartItemService cartservice;

    public CartController(CartItemService cartservice) {
        this.cartservice = cartservice;
    }

    @PostMapping("/addtocart")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<?> addToCart(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @RequestBody AddToCartRequest req
    ) {
        CartItem item = cartservice.addToCart(auth.id(), req);
        return ResponseEntity.ok(item);
    }

    @PutMapping("/addone/{cartItemId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<?> incrementItem(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @PathVariable("cartItemId") UUID cartItemId
    ) {
        CartItem item = cartservice.setQuantity(
                auth.id(), cartItemId, true, 1
        );
        return ResponseEntity.ok(item);
    }


    @PutMapping("/decreaseone/{cartItemId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<?> decrementItem(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @PathVariable("cartItemId") UUID cartItemId
    ) {
        CartItem item = cartservice.setQuantity(
                auth.id(), cartItemId, true, -1
        );
        return ResponseEntity.ok(item);
    }


    @PutMapping("/quantity/{cartItemId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<?> setQuantity(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @PathVariable("cartItemId") UUID cartItemId,
            @RequestBody int qty
    ) {
        CartItem item = cartservice.setQuantity(
                auth.id(), cartItemId, false, qty
        );
        return ResponseEntity.ok(item);
    }


    @PutMapping("/note/{cartItemId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<?> setNote(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @PathVariable("cartItemId") UUID cartItemId,
            @RequestBody String note
    ) {
        CartItem item = cartservice.setNote(
                auth.id(), cartItemId, note
        );
        return ResponseEntity.ok(item);
    }


    @PutMapping("/removefromcart/{cartItemId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<?> deleteCartItem(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @PathVariable("cartItemId") UUID cartItemId
    ) {
        cartservice.deleteFromCart(auth.id(), cartItemId);
        return ResponseEntity.ok("Item deleted !");
    }


    @PutMapping("/addons/{cartItemId}/{addonsId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<?> addAddons(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @PathVariable("cartItemId") UUID cartItemId,
            @PathVariable("addonsId") UUID addonsId
    ) {
        cartservice.addAddons(
                auth.id(), cartItemId, addonsId
        );
        return ResponseEntity.ok("Addon added");
    }

    @PutMapping("/addons/remove/{cartItemId}/{addonsId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<?> deleteAddons(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @PathVariable("cartItemId") UUID cartItemId,
            @PathVariable("addonsId") UUID addonsId
    ) {
        cartservice.removeAddons(
                auth.id(), cartItemId, addonsId
        );
        return ResponseEntity.ok("Addon removed");
    }

    @PutMapping("/savetolater/{cartItemId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<?> saveToLater(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @PathVariable("cartItemId") UUID cartItemId
    ) {
        CartItem item = cartservice.moveToSavelater(
                auth.id(), cartItemId
        );
        return ResponseEntity.ok(item);
    }

    @PutMapping("/movetocart/{cartItemId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<?> moveToCart(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @PathVariable("cartItemId") UUID cartItemId
    ) {
        CartItem item = cartservice.moveToActive(
                auth.id(), cartItemId
        );
        return ResponseEntity.ok(item);
    }

    @GetMapping("/details")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<?> getDetails(
            @AuthenticationPrincipal AuthenticatedUser auth
    ) {
        return ResponseEntity.ok(
                cartservice.getCompleteCartDetails(
                        cartservice.getCartInfo(auth.id())
                )
        );
    }

    @GetMapping("/savedforlater")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<?> getSavedForLaterItems(
            @AuthenticationPrincipal AuthenticatedUser auth
    ) {
        return ResponseEntity.ok(
                cartservice.getSavedForLaterItems(auth.id())
        );
    }

    @GetMapping("/checkout")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<?> checkoutInfo(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @RequestHeader(value = "X-User-Latitude", required = false, defaultValue = "-1.0") double latitude,
            @RequestHeader(value = "X-User-Longitude", required = false, defaultValue = "-1.0") double longitude
    ) {
        List<CartResponse> cartResponseList = cartservice.getCheckoutInfo(auth.id(), latitude, longitude, auth.defaultAddressId());
        return ResponseEntity.ok(
                cartResponseList
        );
    }

    @PutMapping("/clear")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<?> clearCart(
            @AuthenticationPrincipal AuthenticatedUser auth
    ) {
        long deletedItems = cartservice.clearCart(auth.id());
        return ResponseEntity.ok(
                deletedItems + " items were removed"
        );
    }

    @PostMapping("/checkout")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<?> checkout(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @RequestHeader(value = "Idempotency-Key", required = true) String idempotencyKey,
            @RequestHeader(value = "X-User-Latitude", required = false, defaultValue = "-1.0") double latitude,
            @RequestHeader(value = "X-User-Longitude", required = false, defaultValue = "-1.0") double longitude
    ) {
        PaymentWrapper paymentWrapper = cartservice.checkout(auth.id(), UUID.fromString(idempotencyKey), latitude, longitude, auth.defaultAddressId());
        return ResponseEntity.ok(paymentWrapper);
    }
}


