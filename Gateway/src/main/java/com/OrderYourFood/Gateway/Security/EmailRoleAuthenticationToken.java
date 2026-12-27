package com.OrderYourFood.Gateway.Security;

import org.jspecify.annotations.Nullable;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;

public class EmailRoleAuthenticationToken extends AbstractAuthenticationToken {
    private final Object principal;
    private Object credentials;
    private final String role;
    //

    public EmailRoleAuthenticationToken(Object email, String role, String password) {
        super((Collection<? extends GrantedAuthority>) null);
        this.principal = email;
        this.credentials = password;
        this.role = role;
        setAuthenticated(false);
    }

    public EmailRoleAuthenticationToken(Object principal, String role, Collection<? extends GrantedAuthority> authorities){
        super(authorities);
        this.principal = principal;
        this.role = role;
        super.setAuthenticated(true);
    }

    @Override
    public @Nullable Object getCredentials() {
        return credentials;
    }

    @Override
    public @Nullable Object getPrincipal() {
        return principal;
    }

    public String getRole(){
        return role;
    }
}
