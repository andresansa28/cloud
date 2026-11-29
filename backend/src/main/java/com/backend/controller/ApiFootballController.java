package com.backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.backend.service.ApiFootballService;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.JsonNode;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/apifootball")
public class ApiFootballController {

    private final ApiFootballService apiFootballService;

    @GetMapping("/matches")
    public ResponseEntity<JsonNode> getAllMatches(@RequestParam(required = false) String date) {
        String dataIso = apiFootballService.normalizzaDataIso(date);
        JsonNode ret = apiFootballService.fetchFixturesByIsoDate(dataIso);
        return ResponseEntity.ok(ret);
    }

    @GetMapping("/lineups/{id}")
    public ResponseEntity<JsonNode> getFormazione(@PathVariable int id) {
        JsonNode ret = apiFootballService.getFormazionePartita(id);
        return ResponseEntity.ok(ret);
    }

    // GET
    // http://localhost:8080/api/apifootball/teams/statistics?league=135&season=2023&team=489
    @GetMapping("/teams/statistics")
    public ResponseEntity<JsonNode> getStatisticheSquadra(
            @RequestParam int league,
            @RequestParam int season,
            @RequestParam int team) {
        return ResponseEntity.ok(apiFootballService.getStatisticheSquadra(league, season, team));
    }

    // GET
    // http://localhost:8080/api/apifootball/players?league=135&season=2023&team=489&page=1
    @GetMapping("/players")
    public ResponseEntity<JsonNode> getStatisticheCalciatore(
            @RequestParam int league,
            @RequestParam int season,
            @RequestParam int team,
            @RequestParam(defaultValue = "1") int page) {
        return ResponseEntity.ok(apiFootballService.getStatisticheCalciatore(league, season, team, page));
    }

    // GET http://localhost:8080/api/apifootball/standings?league=135&season=2023
    @GetMapping("/standings")
    public ResponseEntity<JsonNode> getClassificheStorico(
            @RequestParam int league,
            @RequestParam int season) {
        return ResponseEntity.ok(apiFootballService.getClassificheStorico(league, season));
    }

    // GET http://localhost:8080/api/apifootball/headtohead?team1=489&team2=505
    @GetMapping("/headtohead")
    public ResponseEntity<JsonNode> getScontriDirettiStorico(
            @RequestParam int team1,
            @RequestParam int team2) {
        return ResponseEntity.ok(apiFootballService.getScontriDirettiStorico(team1, team2));
    }

    // GET http://localhost:8080/api/apifootball/predictions/1563286
    @GetMapping("/predictions/{fixtureId}")
    public ResponseEntity<JsonNode> getPrevisioneAlgoritmo(@PathVariable int fixtureId) {
        return ResponseEntity.ok(apiFootballService.getPrevisioneAlgoritmo(fixtureId));
    }
}