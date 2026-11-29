package com.backend.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.backend.repository.UtenteRepository;
import com.backend.security.SecurityUser;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor 
@Service 
public class UtenteDetailsService implements UserDetailsService{

    private final UtenteRepository repository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return repository.findByUsername(username)
                .map(SecurityUser::new)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }

}
