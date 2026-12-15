package com.backend.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.backend.entity.dto.CompetizioneDto;
import com.backend.entity.dto.PrestazioneCalciatoreDto;
import com.backend.entity.dto.RigaClassificaDto;
import com.backend.entity.dto.StatisticaSquadraDto;
import com.backend.service.DatiStoriciService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/storico")
public class StoricoController {

    private final DatiStoriciService datiStoriciService;

    @GetMapping("/classifica")
    public ResponseEntity<List<RigaClassificaDto>> getClassifica(
            @RequestParam("league") Integer leagueId,
            @RequestParam("season") Integer season) {
        return ResponseEntity.ok(datiStoriciService.getClassificaStorica(leagueId, season));
    }

    @GetMapping("/squadre/statistiche")
    public ResponseEntity<StatisticaSquadraDto> getStatisticheSquadra(
            @RequestParam("league") Integer leagueId,
            @RequestParam("season") Integer season,
            @RequestParam("team") Integer teamId) {
        StatisticaSquadraDto dto = datiStoriciService.getStatisticheSquadraStorica(leagueId, season, teamId);
        if (dto == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/calciatori")
    public ResponseEntity<List<PrestazioneCalciatoreDto>> getPrestazioniCalciatori(
            @RequestParam("league") Integer leagueId,
            @RequestParam("season") Integer season,
            @RequestParam("team") Integer teamId) {
        return ResponseEntity.ok(datiStoriciService.getPrestazioniCalciatoriStoriche(leagueId, season, teamId));
    }

    @GetMapping("/competizioni")
    public List<CompetizioneDto> getCompetizioni() {
        return datiStoriciService.getCampionatiPredefiniti();
    }
    
}
