package com.backend.repository.storico;

import org.springframework.data.jpa.repository.JpaRepository;

import com.backend.entity.storico.PrestazioneCalciatoreStorica;

public interface PrestazioneCalciatoreStoricaRepository extends JpaRepository<PrestazioneCalciatoreStorica,Long> {
    
}
