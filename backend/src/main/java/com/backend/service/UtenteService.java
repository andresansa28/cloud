package com.backend.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.backend.entity.Utente;
import com.backend.repository.UtenteRepository;

import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
public class UtenteService {


    private final UtenteRepository repository;

    private final PasswordEncoder encoder;

    public void saveUtente(String username, String password, String role){
        Utente u = new Utente();
        u.setUsername(username);
        String passwordEncode = encoder.encode(password);
        u.setPassword(passwordEncode);
        u.setRole(role);
        repository.save(u);
    }

    public List<Utente> getAllUtenti(){
        return repository.findAll();
    }

    public boolean eliminaUtenteById(Long id){
        if (repository.existsById(id)) {
            repository.deleteById(id);
            return true;
        }
        return false;
    }

}
