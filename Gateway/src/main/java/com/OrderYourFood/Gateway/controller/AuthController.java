package com.OrderYourFood.Gateway.controller;

import com.OrderYourFood.Gateway.Security.EmailRoleAuthenticationToken;
import com.OrderYourFood.Gateway.config.AuthenticatedUser;
import com.OrderYourFood.Gateway.dto.LoginRequest;
import com.OrderYourFood.Gateway.dto.TokenResponse;
import com.OrderYourFood.Gateway.service.JwtService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthController(AuthenticationManager authenticationManager, JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    //

    @PostMapping("/login")
    public TokenResponse login(@RequestBody LoginRequest req){
        Authentication auth = authenticationManager.authenticate(
                new EmailRoleAuthenticationToken(req.email(), req.role(), req.password())
        );
        //

        AuthenticatedUser authenticatedToken = (AuthenticatedUser) auth.getPrincipal();
        String jwt = jwtService.generateToken(authenticatedToken);

        return new TokenResponse(
                jwt, "JWT_TOKEN", -1, null
        );

    }

    @GetMapping("/me")
    public ResponseEntity<AuthenticatedUser> getCurrentUser(@AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(user);
    }
}
