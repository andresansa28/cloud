package com.backend.entity.dto;

public record SquadraPreferitaDto(
        Integer footballDataTeamId,
        String nome,
        String stemma,
        String competitionCode
) {
}
