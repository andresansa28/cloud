package com.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.backend.entity.SquadraFootballData;

public interface SquadraFootballDataRepository extends JpaRepository<SquadraFootballData, Integer> {

    List<SquadraFootballData> findByCompetitionCodeIgnoreCase(String competitionCode);
}
