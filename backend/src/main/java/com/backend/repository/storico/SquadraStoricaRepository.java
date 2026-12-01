package com.backend.repository.storico;

import org.springframework.data.jpa.repository.JpaRepository;

import com.backend.entity.storico.SquadraStorica;

public interface SquadraStoricaRepository extends JpaRepository<SquadraStorica,Integer> {
    
}
