package com.backend.repository.storico;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.backend.entity.storico.PrestazioneCalciatoreStorica;

public interface PrestazioneCalciatoreStoricaRepository extends JpaRepository<PrestazioneCalciatoreStorica, Long> {

    List<PrestazioneCalciatoreStorica> findByLeagueIdAndSeasonAndSquadraId(
            Integer leagueId, Integer season, Integer squadraId);
}
