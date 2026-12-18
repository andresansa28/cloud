package com.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.backend.entity.CompetizionePreferita;

public interface CompetizionePreferitaRepository extends JpaRepository<CompetizionePreferita, Long> {

    List<CompetizionePreferita> findByUtente_IdOrderByNameAsc(Long utenteId);

    Optional<CompetizionePreferita> findByUtente_IdAndCompetitionId(Long utenteId, Integer competitionId);

    void deleteByUtente_IdAndCompetitionId(Long utenteId, Integer competitionId);
}
