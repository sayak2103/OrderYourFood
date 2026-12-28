package com.OrderYourFood.NotificationService.config; // adjust package per service

import com.OrderYourFood.NotificationService.security.AuthenticatedUser;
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

            if (authentication != null && authentication.getPrincipal() instanceof AuthenticatedUser user) {
                template.header("X-User-Id", user.id().toString());

                if (user.email() != null) {
                    template.header("X-User-Email", user.email());
                }
                if (user.role() != null) {
                    template.header("X-User-Role", user.role());
                }
                template.header("X-User-isLocationEnabled", String.valueOf(user.isLocationEnabled()));

                if (user.defaultAddressId() != null) {
                    template.header("X-User-defaultAddressId", user.defaultAddressId().toString());
                }
            }
        };
    }
}
