package com.backend.repository.storico;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.backend.entity.storico.SquadraStorica;

public interface SquadraStoricaRepository extends JpaRepository<SquadraStorica,Integer> {

    public Optional<SquadraStorica> findById(Integer id);
    
}
