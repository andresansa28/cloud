package com.backend.repository.storico;

import org.springframework.data.jpa.repository.JpaRepository;

import com.backend.entity.storico.RigaClassificaStorica;
import java.util.List;


public interface RigaClassificaStoricaRepository extends JpaRepository<RigaClassificaStorica,Long>{

    public List<RigaClassificaStorica> findByLeagueIdAndSeason(Integer leagueId, Integer season);
    List<RigaClassificaStorica> findByLeagueIdAndSeasonOrderByPosizioneAsc(Integer leagueId, Integer season);
    
}
