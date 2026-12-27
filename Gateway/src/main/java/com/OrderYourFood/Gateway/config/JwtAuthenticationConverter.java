package com.OrderYourFood.Gateway.config;

import com.OrderYourFood.Gateway.Security.EmailRoleAuthenticationToken;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class JwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        String email = jwt.getSubject();
        String role = jwt.getClaimAsString("role");
        UUID userId = UUID.fromString(jwt.getClaimAsString("userId"));

        // Safely handle boolean or string claim
        Boolean locationClaim = jwt.getClaimAsBoolean("isLocationEnabled");
        boolean isLocationEnabled = Boolean.TRUE.equals(locationClaim);

        // Safely handle nullable defaultAddressId
        String addressClaim = jwt.getClaimAsString("defaultAddressId");
        UUID defaultAddressId = (addressClaim != null && !addressClaim.isBlank())
                ? UUID.fromString(addressClaim)
                : null;

        AuthenticatedUser principal = new AuthenticatedUser(
                userId, email, role, isLocationEnabled, defaultAddressId
        );

        List<GrantedAuthority> auths = List.of(new SimpleGrantedAuthority("ROLE_" + role));
        return new EmailRoleAuthenticationToken(principal, role, auths);
    }
}
