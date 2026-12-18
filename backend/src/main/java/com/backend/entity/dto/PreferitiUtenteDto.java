package com.backend.entity.dto;

import java.util.List;

public record PreferitiUtenteDto(
        List<SquadraPreferitaDto> squadre,
        List<CompetizionePreferitaDto> competizioni
) {
}
