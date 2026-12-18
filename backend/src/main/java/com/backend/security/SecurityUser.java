package com.backend.security;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.backend.entity.Utente;

public class SecurityUser implements UserDetails {

    private final Utente Utente;

    public SecurityUser(Utente Utente) {
        this.Utente = Utente;
    }

    public Long getId() {
        return Utente.getId();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        String role = Utente.getRole();
        String prefixedRole = role.startsWith("ROLE_") ? role : "ROLE_" + role;
        return List.of(new SimpleGrantedAuthority(prefixedRole));
    }

    @Override
    public String getPassword() {
        return Utente.getPassword();
    }

    @Override
    public String getUsername() {
        return Utente.getUsername();
    }

    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return true; }
}