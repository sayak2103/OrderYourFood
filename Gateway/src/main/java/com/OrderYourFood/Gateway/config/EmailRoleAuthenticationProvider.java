package com.OrderYourFood.Gateway.config;

import com.OrderYourFood.Gateway.Security.EmailRoleAuthenticationToken;
import com.OrderYourFood.Gateway.dto.UserWrapper;
import com.OrderYourFood.Gateway.repository.UserConnection;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class EmailRoleAuthenticationProvider implements AuthenticationProvider {
    private final UserConnection userConnection;
    private final PasswordEncoder passwordEncoder;

    public EmailRoleAuthenticationProvider(UserConnection userConnection, PasswordEncoder passwordEncoder) {
        this.userConnection = userConnection;
        this.passwordEncoder = passwordEncoder;

    }

    //
    @Override
    public Authentication authenticate(Authentication auth){
        EmailRoleAuthenticationToken token = (EmailRoleAuthenticationToken) auth;
        String email = token.getPrincipal().toString();
        String rawPassword = token.getCredentials().toString();
        String role = token.getRole();
        //
        UserWrapper user = userConnection.loginDetails(email, role)
                .orElseThrow(
                        () -> (new BadCredentialsException(("User not found with given Credentials")))
                );
        //
        if(!passwordEncoder.matches(rawPassword, user.password()))
            throw new BadCredentialsException("Invalid Login Credentials");
        //
        AuthenticatedUser principal = new AuthenticatedUser(
                user.id(),user.email(),user.userRole().toString(),user.isLocationEnabled(), user.defaultAddressId()

        );
        //
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("ROLE_" + user.userRole().toString())
        );
        return new EmailRoleAuthenticationToken(principal, role, authorities);
    }
    //
    @Override
    public boolean supports(Class<?> authentication){
        return EmailRoleAuthenticationToken.class.isAssignableFrom(authentication);
    }
}
