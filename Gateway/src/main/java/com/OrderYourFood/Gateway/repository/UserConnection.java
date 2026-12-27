package com.OrderYourFood.Gateway.repository;

import com.OrderYourFood.Gateway.dto.UserWrapper;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.Optional;

@FeignClient("USER-SERVICE")
public interface UserConnection {

    @GetMapping("/user/login/{email}")
    public List<UserWrapper> loginAuthentication(
            @PathVariable("email") String email
    );

    @GetMapping("/user/login/{email}/{role}")
    public Optional<UserWrapper> loginDetails(
            @PathVariable("email") String email,
            @PathVariable("role") String role
    );


}
