package com.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.backend.entity.SquadraPreferita;

public interface SquadraPreferitaRepository extends JpaRepository<SquadraPreferita, Long> {

    List<SquadraPreferita> findByUtente_IdOrderByNomeAsc(Long utenteId);

    Optional<SquadraPreferita> findByUtente_IdAndFootballDataTeamId(Long utenteId, Integer footballDataTeamId);

    void deleteByUtente_IdAndFootballDataTeamId(Long utenteId, Integer footballDataTeamId);
}
