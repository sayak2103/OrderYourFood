package com.OrderYourFood.NotificationService.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Component
public class GatewayHeaderAuthFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String userId = request.getHeader("X-User-Id");
        String email = request.getHeader("X-User-Email");
        String role = request.getHeader("X-User-Role");
        String isLocationEnabled = request.getHeader("X-User-isLocationEnabled");
        String defaultAddressId = request.getHeader("X-User-defaultAddressId");
        UUID parsedDefaultAddressId = (defaultAddressId != null && !defaultAddressId.isBlank())
                ? UUID.fromString(defaultAddressId)
                : null;


        if (userId != null && role != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            String cleanRole = role.replaceFirst("^ROLE_", "");
            AuthenticatedUser principal = new AuthenticatedUser(
                    UUID.fromString(userId), email, cleanRole,
                    Boolean.parseBoolean(isLocationEnabled), parsedDefaultAddressId
            );

            List<GrantedAuthority> authorities = List.of(
                    new SimpleGrantedAuthority("ROLE_" + cleanRole)
            );

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(principal, null, authorities);
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        filterChain.doFilter(request, response);
    }
}
