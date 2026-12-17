package com.backend.controller;

// Controller per gestire le API di football-data.org (partite, competizioni, squadre, marcatori)

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.backend.service.FootballOrgService;
import com.backend.service.SquadraFootballDataService;

import lombok.RequiredArgsConstructor;
import tools.jackson.databind.JsonNode;

@RestController
@RequestMapping("/api/football")
@RequiredArgsConstructor
public class FootballOrgController {

    private final FootballOrgService footballService;
    private final SquadraFootballDataService squadraFootballDataService;

    @GetMapping
    public String testConnessione() {
        return "Connessione c'è";
    }

    @GetMapping("/matches")
    public ResponseEntity<JsonNode> allMatchesToday() {
        return ResponseEntity.ok(footballService.getTodayMatches());
    }

    @GetMapping("/matches/data")
    public ResponseEntity<JsonNode> allMatchesInDate(@RequestParam String date) {
        return ResponseEntity.ok(footballService.getMatchesInData(date));
    }

    @GetMapping("/competitions")
    public ResponseEntity<JsonNode> getCompetizioni() {
        return ResponseEntity.ok(footballService.getAllCompetizioni());
    }

    @GetMapping("/competition/{id}/standings")
    public ResponseEntity<JsonNode> getClassificaCompetizione(@PathVariable String id) {
        return ResponseEntity.ok(footballService.getClassificaCompetizione(id));
    }

    // GET http://localhost:8080/api/football/competition/SA/scorers?limit=50
    @GetMapping("/competition/{code}/scorers")
    public ResponseEntity<JsonNode> getMarcatori(
            @PathVariable String code,
            @RequestParam(defaultValue = "50") int limit) {
        return ResponseEntity.ok(footballService.getMarcatoriCompetizione(code, limit));
    }

    // GET http://localhost:8080/api/football/competition/SA/matches?status=FINISHED
    @GetMapping("/competition/{code}/matches")
    public ResponseEntity<JsonNode> getPartiteCompetizione(
            @PathVariable String code,
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(footballService.getPartiteCompetizione(code, status));
    }

    // GET http://localhost:8080/api/football/team/108
    @GetMapping("/team/{teamId}")
    public ResponseEntity<JsonNode> getDettaglioSquadra(@PathVariable int teamId) {
        return ResponseEntity.ok(footballService.getDettaglioSquadra(teamId));
    }

    // GET http://localhost:8080/api/football/team/108/matches
    @GetMapping("/team/{teamId}/matches")
    public ResponseEntity<JsonNode> getPartiteSquadra(@PathVariable int teamId) {
        return ResponseEntity.ok(footballService.getPartiteSquadra(teamId));
    }

    @GetMapping("/team/lookup")
    public ResponseEntity<Map<String, Object>> lookupSquadra(
            @RequestParam("teamName") String teamName,
            @RequestParam(value = "competitionCode", required = false) String competitionCode) {
        return squadraFootballDataService.cercaSquadraPerNome(teamName, competitionCode)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}