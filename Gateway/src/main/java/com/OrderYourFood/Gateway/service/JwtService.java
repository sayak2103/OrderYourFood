package com.OrderYourFood.Gateway.service;

import com.OrderYourFood.Gateway.config.AuthenticatedUser;
import com.OrderYourFood.Gateway.dto.TokenResponse;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class JwtService {
    private final Duration lifeTime = Duration.ofMinutes(180);
    private final JwtEncoder encoder;

    public JwtService(JwtEncoder encoder) {
        this.encoder = encoder;
    }

    public String generateToken(AuthenticatedUser auth) {
        Instant now = Instant.now();
        String role = auth.role().replaceFirst("^ROLE_","");
        JwtClaimsSet.Builder claimsBuilder = JwtClaimsSet.builder()
                .issuer("OrderYourFood")
                .subject(auth.getName())
                .issuedAt(now)
                .expiresAt(now.plus(lifeTime))
                .id(UUID.randomUUID().toString())
                .claim("userId", auth.id().toString())
                .claim("role", role)
                .claim("isLocationEnabled", auth.isLocationEnabled());

        if (auth.defaultAddressId() != null) {
            claimsBuilder.claim("defaultAddressId", auth.defaultAddressId().toString());
        }


        String token =  encoder.encode(
                JwtEncoderParameters.from(
                        claimsBuilder.build()
                )
        ).getTokenValue();
        return token;
    }
}
