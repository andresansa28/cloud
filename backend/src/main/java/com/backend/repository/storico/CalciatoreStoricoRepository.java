package com.backend.repository.storico;

import org.springframework.data.jpa.repository.JpaRepository;

import com.backend.entity.storico.CalciatoreStorico;

public interface CalciatoreStoricoRepository extends JpaRepository<CalciatoreStorico,Integer>{
    
}
