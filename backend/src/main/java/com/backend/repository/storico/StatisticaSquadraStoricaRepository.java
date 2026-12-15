package com.backend.repository.storico;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.backend.entity.storico.StatisticaSquadraStorica;

public interface StatisticaSquadraStoricaRepository extends JpaRepository<StatisticaSquadraStorica, Long> {

    Optional<StatisticaSquadraStorica> findByLeagueIdAndSeasonAndSquadraId(
            Integer leagueId, Integer season, Integer squadraId);
}
