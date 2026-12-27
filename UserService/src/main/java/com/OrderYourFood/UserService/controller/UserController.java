package com.OrderYourFood.UserService.controller;

import com.OrderYourFood.UserService.dto.*;
import com.OrderYourFood.UserService.security.AuthenticatedUser;
import com.OrderYourFood.UserService.service.UserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/user")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public UserWrapper registerCustomer(@RequestBody CreateUserRequest req){
        return userService.registerUser(req, req.role());
    }

    @GetMapping("/info")
    public UserWrapper getCurrentProfileInfo(@AuthenticationPrincipal AuthenticatedUser auth){
        return userService.loadUserByEmailAndRole(
                auth.email(), auth.role(), false
        );
    }

    @PutMapping("/info")
    public UserWrapper updateProfileDetails(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @RequestBody UpdateProfileRequest req
            ){
        return userService.updateProfileDetails(auth.id(), req);
    }

    @PutMapping("/info/password")
    public UserWrapper updateProfilePassword(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @RequestBody UpdatePasswordRequest req
    ){
        return userService.updatePassword(auth.id(), req.oldPassword(), req.newPassword());
    }

    @PutMapping("/location")
    public Map<String, Object> updateLocationPermission(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @RequestParam boolean enabled) {
        boolean updated = userService.setEnableLocation(auth.id(), enabled);
        return Map.of("userId", auth.id(), "isLocationEnabled", updated);
    }



    /// ///////////////////////////////////////////////////////////////// ADMIN

    @GetMapping("/login/{email}/{role}")
    @PreAuthorize("hasRole('ADMIN')")
    public UserWrapper getLoginInfo(@PathVariable("email") String email,
                                    @PathVariable("role") String role){
        return userService.loadUserByEmailAndRole(email, role, true);

    }

    @GetMapping("/info/email/{email}")
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserWrapper> getInfoByEmail(@PathVariable("email") String email){
        return userService.getUsersByEmail(email, true);
    }

    @GetMapping("/info/role/{role}")
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserWrapper> getInfoByRole(@PathVariable("role") String role){
        return userService.getUsersByUserRole(role, true);
    }



    /// /////////////////////////////////////////////////////////////////////Addr

    @GetMapping("/address/all")
    public List<AddressWrapper> getAllUserAddresses(@AuthenticationPrincipal AuthenticatedUser auth) {
        return userService.getAddressInfo(auth.id());
    }

    @PutMapping("/address/setdefault/{id}")
    public AddressWrapper setdefaultAddress(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @PathVariable("id") UUID addressId
    ){
         return userService.setDefaultAddress(auth.id(), addressId);
    }

    @PostMapping("/address/new")
    public AddressWrapper addAddress(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @RequestBody AddressDetails details
            ){
        return userService.addAddress(auth.id(), details);
    }

    @PutMapping("/address/update")
    public AddressWrapper updateAddress(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @RequestBody UpdateAddressRequest req) {
        return userService.updateAddress(auth.id(), req);
    }

    @DeleteMapping("/address/{id}")
    public AddressWrapper deleteAddress(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @PathVariable("id") UUID id
    ){
        return userService.deleteAddress(auth.id(), id);
    }

}
