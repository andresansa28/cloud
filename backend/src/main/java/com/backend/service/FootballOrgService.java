package com.backend.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.backend.exception.ErroreApiEsterna;

import tools.jackson.databind.JsonNode;

@Service
public class FootballOrgService {

    private RestClient restClient = null;

    public FootballOrgService() {
        this.restClient = RestClient.builder()
                .baseUrl("https://api.football-data.org/v4")
                .defaultHeader("X-Auth-Token", "05b6541521074e0e83f49918352ca1c6")
                .build();
    }

    @Cacheable(value = "datiApi")
    public JsonNode getTodayMatches() {
        return restClient.get()
                .uri("/matches")
                .retrieve()
                .onStatus(HttpStatusCode::isError, (request, response) -> {
                    throw new ErroreApiEsterna("L'API esterna ha risposto con errore HTTP " + response.getStatusCode());
                })
                .body(JsonNode.class);
    }

    // @Cacheable(value = "datiApi", key = "#date")
    public JsonNode getMatchesInData(String date) {
        DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        LocalDate giornoIniziale = LocalDate.parse(date, inputFormatter);
        LocalDate giornoDopo = giornoIniziale.plusDays(1);
        String giornoInizaleConvertita = giornoIniziale.format(outputFormatter);
        String giornoDopoConvertita = giornoDopo.format(outputFormatter);

        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/matches")
                        .queryParam("dateFrom", giornoInizaleConvertita)
                        .queryParam("dateTo", giornoDopoConvertita)
                        .build())
                .retrieve()
                .onStatus(HttpStatusCode::isError, (request, response) -> {
                    throw new ErroreApiEsterna("L'API esterna ha risposto con errore HTTP " + response.getStatusCode());
                })
                .body(JsonNode.class);
    }

    public JsonNode getClassificaCompetizione(String codeCompetizione) {
        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/competitions")
                        .pathSegment(codeCompetizione, "standings")
                        .build())
                .retrieve()
                .onStatus(HttpStatusCode::isError, (request, response) -> {
                    throw new ErroreApiEsterna("L'API esterna ha risposto con errore HTTP " + response.getStatusCode());
                })
                .body(JsonNode.class);
    }

    public JsonNode getAllCompetizioni() {
        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/competitions")
                        .build())
                .retrieve()
                .onStatus(HttpStatusCode::isError, (request, response) -> {
                    throw new ErroreApiEsterna("L'API esterna ha risposto con errore HTTP " + response.getStatusCode());
                })
                .body(JsonNode.class);
    }

    public JsonNode getSquadreCompetizione(String competitionCode) {
        String code = competitionCode.trim().toUpperCase(Locale.ROOT);
        return restClient.get()
                .uri("/competitions/{code}/teams", code)
                .retrieve()
                .onStatus(HttpStatusCode::isError, (request, response) -> {
                    throw new ErroreApiEsterna("football-data.org errore HTTP " + response.getStatusCode());
                })
                .body(JsonNode.class);
    }

    public JsonNode getSquadraById(String id) {

        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/competitions")
                        .pathSegment(id)
                        .build())
                .retrieve()
                .onStatus(HttpStatusCode::isError, (request, response) -> {
                    throw new ErroreApiEsterna("L'API esterna ha risposto con errore HTTP " + response.getStatusCode());
                })
                .body(JsonNode.class);
    }

    // Recupera classifica marcatori, assist e rigori della competizione corrente
    @Cacheable(value = "marcatoriCompetizione", key = "{#code, #limit}")
    public JsonNode getMarcatoriCompetizione(String code, int limit) {
        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/competitions/{code}/scorers")
                        .queryParam("limit", limit)
                        .build(code))
                .retrieve()
                .onStatus(HttpStatusCode::isError, (request, response) -> {
                    throw new ErroreApiEsterna("football-data.org errore HTTP " + response.getStatusCode());
                })
                .body(JsonNode.class);
    }

    // Recupera le partite della competizione (es. status=FINISHED) per calcolare
    // metriche e trend per giornata, competizione corrente
    @Cacheable(value = "partiteCompetizione", key = "{#code, #status}")
    public JsonNode getPartiteCompetizione(String code, String status) {
        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/competitions/{code}/matches")
                        .queryParamIfPresent("status", java.util.Optional.ofNullable(status).filter(s -> !s.isBlank()))
                        .build(code))
                .retrieve()
                .onStatus(HttpStatusCode::isError, (request, response) -> {
                    throw new ErroreApiEsterna("football-data.org errore HTTP " + response.getStatusCode());
                })
                .body(JsonNode.class);
    }

    // Anagrafica club, allenatore, competizioni attive e rosa attuale
    @Cacheable(value = "dettaglioSquadraCorrente", key = "#teamId")
    public JsonNode getDettaglioSquadra(int teamId) {
        return restClient.get()
                .uri("/teams/{id}", teamId)
                .retrieve()
                .onStatus(HttpStatusCode::isError, (request, response) -> {
                    throw new ErroreApiEsterna("football-data.org errore HTTP " + response.getStatusCode());
                })
                .body(JsonNode.class);
    }

    // Tutte le partite della squadra nella stagione corrente (disputate e future)
    @Cacheable(value = "partiteSquadraCorrente", key = "#teamId")
    public JsonNode getPartiteSquadra(int teamId) {
        return restClient.get()
                .uri("/teams/{id}/matches", teamId)
                .retrieve()
                .onStatus(HttpStatusCode::isError, (request, response) -> {
                    throw new ErroreApiEsterna("football-data.org errore HTTP " + response.getStatusCode());
                })
                .body(JsonNode.class);
    }

//non posso recuperare i dati dei giocatori della stagione corrente perchè ci sono i limti in entrambe le api
//     curl -X GET "https://api.football-data.org/v4/persons/150634/matches?status=FINISHED" \
//   -H "X-Auth-Token: 05b6541521074e0e83f49918352ca1c6"
// {"filters":{"limit":15,"offset":0,"competitions":"DJL,ELC,FLC","permission":"TIER_ONE","status":["FINISHED"]},"resultSet":{"count":0},
// "aggregations":"As this a CPU intensive operation, this is only available for paid subscriptions.","person":{"id":150634,"name":"Million Manhoef",
// "firstName":"Million","lastName":"Manhoef","dateOfBirth":"2002-01-03","nationality":"Netherlands","section":"Offence","position":null,
// "shirtNumber":null,"lastUpdated":"2026-07-15T09:33:21Z"},"matches":[]}%

}
