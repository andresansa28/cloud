package com.backend.repository.storico;

import org.springframework.data.jpa.repository.JpaRepository;

import com.backend.entity.storico.RigaClassificaStorica;

public interface RigaClassificaStoricaRepository extends JpaRepository<RigaClassificaStorica,Long>{
    
}
