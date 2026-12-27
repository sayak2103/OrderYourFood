package com.OrderYourFood.UserService.service;

import com.OrderYourFood.UserService.dto.*;
import com.OrderYourFood.UserService.entity.EntityType;
import com.OrderYourFood.UserService.entity.User;
import com.OrderYourFood.UserService.entity.UserRole;
import com.OrderYourFood.UserService.exception.BadRequestException;
import com.OrderYourFood.UserService.exception.ResourceNotFoundException;
import com.OrderYourFood.UserService.repository.AddressConnection;
import com.OrderYourFood.UserService.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AddressConnection addressConnection;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, AddressConnection addressConnection) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.addressConnection = addressConnection;
    }
    private UserRole parseRole(String role){
        return switch (role) {
            case "CUSTOMER" -> UserRole.CUSTOMER;
            case "RESTAURANT_ADMIN" -> UserRole.RESTAURANT_ADMIN;
            case "ADMIN" -> UserRole.ADMIN;
            case "DELIVERY_PARTNER" -> UserRole.DELIVERY_PARTNER;
            default -> throw new BadRequestException("Invalid role for user creation");
        };
    }

    /// ///////////////////////////////////////////////////////////////////////////////////////

    public UserWrapper loadUserByEmailAndRole(String email, String role, boolean includePassword){
        UserRole userRole = parseRole(role);
        return UserWrapper.from(userRepository.findByEmailAndUserRole(email.toLowerCase(), userRole)
                .orElseThrow(
                        () -> (new ResourceNotFoundException("email : "+ email + " with role : "+ role + " is not registered"))
                ),
                includePassword
        );
    }

    public List<UserWrapper> getUsersByEmail(String email, boolean includePassword){
        return userRepository.findAllByEmail(email).stream()
                .map((u)->(UserWrapper.from(u, includePassword)))
                .toList();
    }
    public List<UserWrapper> getUsersByUserRole(String role, boolean includePassword) {
        return userRepository.findAllByUserRole(parseRole(role)).stream()
                .map((u)->(UserWrapper.from(u, includePassword)))
                .toList();
    }

    public List<AddressWrapper> getAddressInfo(UUID id){
        return addressConnection.getAllAddress(id);
    }

    /// /////////////////////////////////////////////////////////////////////////////////

    @Transactional
    public UserWrapper registerUser(CreateUserRequest req, String role){
        UserRole userRole = parseRole(role);
        if(userRole==UserRole.ADMIN)
            throw new BadRequestException("Admin cannot be registered from the frontend");
        //
        String email = req.email().trim().toLowerCase();
        if(userRepository.existsByEmailAndUserRole(email.toLowerCase(), userRole))
            throw new BadRequestException("User already created with the role. try Forget Password");

        if(userRole==UserRole.DELIVERY_PARTNER && !req.isLocationEnabled())
            throw new BadRequestException("Location must be enabled for delivery agent");

        if(userRole==UserRole.CUSTOMER && !req.isLocationEnabled() && req.addressList()!=null && req.addressList().isEmpty())
            throw new BadRequestException("Enable location or add new address to register");

        User user = new User(
                req.name(),
                email,
                passwordEncoder.encode(req.password()),
                userRole,
                req.isLocationEnabled(),
                req.phoneNumber()
        );
        userRepository.save(user);

        if(req.addressList()!=null){
            List<CreateAddressRequest> addressRequest = req.addressList().stream()
                    .map(a -> CreateAddressRequest.from(
                            user.getId(), EntityType.CUSTOMER, a
                    )).toList();
            List<AddressWrapper> addressWrappers = addressRequest.stream()
                    .map(
                            a -> CompletableFuture.supplyAsync(
                                    () -> (addressConnection.createAddress(a))
                            )
                    )
                    .map(CompletableFuture::join)
                    .toList();
            user.setDefaultAddress(addressWrappers.getFirst().id());
        }
        userRepository.saveAndFlush(user);
        userRepository.save(user);
        return UserWrapper.from(user, false);
    }

    @Transactional
    public AddressWrapper setDefaultAddress(UUID userId, UUID addressId){
        AddressWrapper addressWrapper = addressConnection.getAddress(addressId)
                .orElseThrow(
                        () -> (new ResourceNotFoundException("Address not found"))
                );
        if((!Objects.equals(addressWrapper.entityId(), userId)))
            throw new BadRequestException("You donot own the address");
        User user = userRepository.lockById(userId)
                .orElseThrow(
                        () -> (new ResourceNotFoundException("User doesnot exixts"))
                );
        user.setDefaultAddress(addressWrapper.id());
        userRepository.save(user);
        return addressWrapper;
    }

    @Transactional
    public boolean setEnableLocation(UUID userId, boolean isLocationEnabled){
        User user = userRepository.lockById(userId)
                .orElseThrow(
                        () -> (new ResourceNotFoundException("No such user to operate"))
                );
        user.setLocationEnabled(isLocationEnabled);
        return true;
    }

    @Transactional
    public AddressWrapper updateAddress(UUID userId, UpdateAddressRequest updateAddressRequest){
        if (!Objects.equals(updateAddressRequest.entityId(), userId)) {
            throw new BadRequestException("You do not own this address");
        }
        return addressConnection.updateAddress(updateAddressRequest);
    }

    @Transactional
    public AddressWrapper deleteAddress(UUID userId, UUID addressId){
        AddressWrapper addressWrapper = addressConnection.getAddress(addressId)
                .orElseThrow(
                        () -> (new ResourceNotFoundException("Address not found, could not delete !"))
                );
        if((!Objects.equals(addressWrapper.entityId(), userId)))
            throw new BadRequestException("Cannot delete the address you donot own.");

        return addressConnection.deleteAddress(addressId);
    }

    @Transactional
    public AddressWrapper addAddress(UUID userId, AddressDetails details){
        return addressConnection.createAddress(
                CreateAddressRequest.from(
                        userId, EntityType.CUSTOMER, details
                )
        );
    }


    @Transactional
    public UserWrapper updateProfileDetails(UUID id, UpdateProfileRequest req) {
        User user = userRepository.lockById(id)
                .orElseThrow(
                        ()->(new ResourceNotFoundException("User Not found for the given Id"))
                );
        user.setName(req.name());
        user.setPhoneNumber(req.phoneNumber());
        user.setEmail(req.email());
        userRepository.save(user);
        return UserWrapper.from(user, false);
    }

    @Transactional
    public UserWrapper updatePassword(UUID userId, String oldPassword, String newPassword){
        User user = userRepository.lockById(userId)
                .orElseThrow(
                        ()->(new ResourceNotFoundException("User Not found for the given Id"))
                );
        if(!passwordEncoder.matches(oldPassword,user.getPassword()))
            throw new BadRequestException("Incorrect old Password");

        user.setPassword(
                passwordEncoder.encode(newPassword)
        );
        userRepository.save(user);
        return UserWrapper.from(user, false);
    }
}
