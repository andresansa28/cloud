package com.backend.controller;

import org.springframework.web.bind.annotation.RestController;

import com.backend.service.UtenteService;

import lombok.RequiredArgsConstructor;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;


@RestController 
@RequestMapping("/api/auth")
@RequiredArgsConstructor 
public class AuthController {

    private final UtenteService utenteService;

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody Map<String, String> payload) {
        String username = payload.get("username");
        String password = payload.get("password");
        String role = payload.get("role");
        
        
        utenteService.saveUtente(username, password, role);
        
        return ResponseEntity.ok("Utente registrato con successo");
    }
    
}
