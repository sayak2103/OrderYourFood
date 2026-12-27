package com.OrderYourFood.RestaurantService.config; // adjust package per service

import com.OrderYourFood.RestaurantService.security.AuthenticatedUser;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@Configuration
public class FeignAuthInterceptorConfig {

    @Bean
    public RequestInterceptor userHeaderForwardingInterceptor() {
        return (RequestTemplate template) -> {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            if (authentication != null && authentication.getPrincipal() instanceof AuthenticatedUser(
                    java.util.UUID id, String email, String role, boolean isLocationEnabled,
                    java.util.UUID defaultAddressId
            )) {
                template.header("X-User-Id", id.toString());

                if (email != null) {
                    template.header("X-User-Email", email);
                }
                if (role != null) {
                    template.header("X-User-Role", role);
                }
                template.header("X-User-isLocationEnabled", String.valueOf(isLocationEnabled));

                if (defaultAddressId != null) {
                    template.header("X-User-defaultAddressId", defaultAddressId.toString());
                }
            }
        };
    }
}
