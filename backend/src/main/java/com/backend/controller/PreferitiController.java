package com.backend.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.backend.entity.dto.CompetizionePreferitaDto;
import com.backend.entity.dto.PreferitiUtenteDto;
import com.backend.entity.dto.SquadraPreferitaDto;
import com.backend.service.PreferitiService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/preferiti")
@RequiredArgsConstructor
public class PreferitiController {

    private final PreferitiService preferitiService;

    @GetMapping("/{utenteId}")
    public ResponseEntity<PreferitiUtenteDto> getPreferitiUtente(@PathVariable Long utenteId) {
        return ResponseEntity.ok(preferitiService.getPreferitiUtente(utenteId));
    }

    @GetMapping("/{utenteId}/squadre")
    public ResponseEntity<List<SquadraPreferitaDto>> getSquadrePreferite(@PathVariable Long utenteId) {
        return ResponseEntity.ok(preferitiService.getSquadrePreferite(utenteId));
    }

    @PostMapping("/{utenteId}/squadre")
    public ResponseEntity<SquadraPreferitaDto> aggiungiSquadraPreferita(
            @PathVariable Long utenteId,
            @RequestBody SquadraPreferitaDto dto
    ) {
        return ResponseEntity.ok(preferitiService.aggiungiSquadraPreferita(utenteId, dto));
    }

    @DeleteMapping("/{utenteId}/squadre/{footballDataTeamId}")
    public ResponseEntity<Void> rimuoviSquadraPreferita(
            @PathVariable Long utenteId,
            @PathVariable Integer footballDataTeamId
    ) {
        preferitiService.rimuoviSquadraPreferita(utenteId, footballDataTeamId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{utenteId}/competizioni")
    public ResponseEntity<List<CompetizionePreferitaDto>> getCompetizioniPreferite(@PathVariable Long utenteId) {
        return ResponseEntity.ok(preferitiService.getCompetizioniPreferite(utenteId));
    }

    @PostMapping("/{utenteId}/competizioni")
    public ResponseEntity<CompetizionePreferitaDto> aggiungiCompetizionePreferita(
            @PathVariable Long utenteId,
            @RequestBody CompetizionePreferitaDto dto
    ) {
        return ResponseEntity.ok(preferitiService.aggiungiCompetizionePreferita(utenteId, dto));
    }

    @DeleteMapping("/{utenteId}/competizioni/{competitionId}")
    public ResponseEntity<Void> rimuoviCompetizionePreferita(
            @PathVariable Long utenteId,
            @PathVariable Integer competitionId
    ) {
        preferitiService.rimuoviCompetizionePreferita(utenteId, competitionId);
        return ResponseEntity.noContent().build();
    }
}
