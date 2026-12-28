package com.OrderYourFood.Gateway.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.*;

@Component
public class DownstreamIdentityFilter extends OncePerRequestFilter {

    private static final List<String> IP_HEADERS = List.of(
            "X-Forwarded-For",
            "Proxy-Client-IP",
            "WL-Proxy-Client-IP",
            "HTTP_X_FORWARDED_FOR",
            "HTTP_X_FORWARDED",
            "HTTP_FORWARDED_FOR",
            "HTTP_FORWARDED",
            "X-Real-IP"
    );

    // Every header added to customHeaders MUST be listed here (in lowercase)
    private static final Set<String> TRUSTED_HEADERS = Set.of(
            "Idempotence-Key",
            "x-user-id",
            "x-user-email",
            "x-user-role",
            "x-user-islocationenabled",
            "x-user-defaultaddressid",
            "x-client-ip"
    );

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        Map<String, String> customHeaders = new HashMap<>();

        // 1. Extract IP of the user
        String clientIp = extractClientIp(request);
        if (clientIp != null && !clientIp.isBlank()) {
            customHeaders.put("x-client-ip", clientIp);
        }

        // 2. Build custom headers if the user is authenticated
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof AuthenticatedUser(
                UUID id, String email, String role, boolean isLocationEnabled, UUID defaultAddressId
        )) {
            customHeaders.put("x-user-id", id.toString());
            customHeaders.put("x-user-email", email);
            customHeaders.put("x-user-role", role);
            customHeaders.put("x-user-islocationenabled", Boolean.toString(isLocationEnabled));
            if (defaultAddressId != null) {
                customHeaders.put("x-user-defaultaddressid", defaultAddressId.toString());
            }
        }

        // 3. Wrap request to: (1) strip spoofed headers from client, (2) inject verified ones
        HttpServletRequestWrapper mutatedRequest = new HttpServletRequestWrapper(request) {
            @Override
            public String getHeader(String name) {
                if (name != null && TRUSTED_HEADERS.contains(name.toLowerCase())) {
                    return customHeaders.get(name.toLowerCase());
                }
                return super.getHeader(name);
            }

            @Override
            public Enumeration<String> getHeaders(String name) {
                if (name != null && TRUSTED_HEADERS.contains(name.toLowerCase())) {
                    String val = customHeaders.get(name.toLowerCase());
                    return val != null ? Collections.enumeration(List.of(val)) : Collections.emptyEnumeration();
                }
                return super.getHeaders(name);
            }

            @Override
            public Enumeration<String> getHeaderNames() {
                Set<String> names = new LinkedHashSet<>();
                Enumeration<String> original = super.getHeaderNames();
                while (original.hasMoreElements()) {
                    String header = original.nextElement();
                    if (!TRUSTED_HEADERS.contains(header.toLowerCase())) {
                        names.add(header);
                    }
                }
                names.addAll(customHeaders.keySet());
                return Collections.enumeration(names);
            }
        };

        filterChain.doFilter(mutatedRequest, response);
    }

    private String extractClientIp(HttpServletRequest request) {
        for (String header : IP_HEADERS) {
            String ipList = request.getHeader(header);
            if (ipList != null && !ipList.isBlank() && !"unknown".equalsIgnoreCase(ipList)) {
                // X-Forwarded-For can contain multiple IPs ("client, proxy1, proxy2"); take the first
                return ipList.split(",")[0].trim();
            }
        }
        return request.getRemoteAddr();
    }
}
