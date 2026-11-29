package com.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.backend.entity.Utente;
import com.backend.service.UtenteService;

import lombok.RequiredArgsConstructor;

@RestController 
@RequiredArgsConstructor 
@RequestMapping ("/api/utenti")
public class UserController {

    private final UtenteService service;

    @GetMapping
    public ResponseEntity<List<Utente>> allUtenti() {
        List<Utente> ret = service.getAllUtenti();
        return ResponseEntity.ok(ret);
    }

    @DeleteMapping("/elimina/{id}")
    public ResponseEntity<String> eliminaUtente(@PathVariable Long id){
        if (service.eliminaUtenteById(id)) {
            return ResponseEntity.ok("Utente eliminato");
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Utente non trovato");
    }
    
}
