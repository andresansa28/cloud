package com.backend.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.backend.exception.ErroreApiEsterna;
import tools.jackson.databind.JsonNode;

@Service
public class ApiFootballService {

    private final RestClient restClient;

    public ApiFootballService() {
        this.restClient = RestClient.builder()
                .baseUrl("https://v3.football.api-sports.io")
                .defaultHeader("x-apisports-key", "474b990a38c0bf5c0ff68219797de05b")
                .build();
    }

    // Converte qualsiasi data ("dd/MM/yyyy", "yyyy-MM-dd" o null) nel formato ISO "yyyy-MM-dd"
    public String normalizzaDataIso(String date) {
        DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        if (date == null || date.isBlank()) {
            return LocalDate.now().format(outputFormatter);
        }
        if (dataGiaFormattata(date, outputFormatter)) {
            return date;
        }
        LocalDate parsed = LocalDate.parse(date, inputFormatter);
        return parsed.format(outputFormatter);
    }

    // 1. Recupera tutte le partite di una data ISO e le salva in cache
    @Cacheable(value = "partiteOggiApiFootball", key = "#dataIso")
    public JsonNode fetchFixturesByIsoDate(String dataIso) {
        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/fixtures")
                        .queryParam("date", dataIso)
                        .queryParam("timezone", "Europe/Rome")
                        .build())
                .retrieve()
                .onStatus(HttpStatusCode::isError, (request, response) -> {
                    throw new ErroreApiEsterna("L'API esterna ha risposto con errore HTTP " + response.getStatusCode());
                })
                .body(JsonNode.class);
    }

    // 2. Recupera dettaglio completo del match (risultato, eventi, formazioni, statistiche) e salva in cache
    @Cacheable(value = "apiFootballLineups", key = "#id")
    public JsonNode getFormazionePartita(int id) {
        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/fixtures")
                        .queryParam("id", id)
                        .build())
                .retrieve()
                .onStatus(HttpStatusCode::isError, (request, response) -> {
                    throw new ErroreApiEsterna("L'API esterna ha risposto con errore HTTP " + response.getStatusCode());
                })
                .body(JsonNode.class);
    }

    private boolean dataGiaFormattata(String data, DateTimeFormatter formatter) {
        try {
            LocalDate.parse(data, formatter);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    // 1. Statistiche stagionali squadra (2022-2024 su piano free)
@Cacheable(value = "statisticheSquadra", key = "{#leagueId, #seasonId, #teamId}")
public JsonNode getStatisticheSquadra(int leagueId, int seasonId, int teamId) {
    return restClient.get()
            .uri(uriBuilder -> uriBuilder
                    .path("/teams/statistics")
                    .queryParam("league", leagueId)
                    .queryParam("season", seasonId)
                    .queryParam("team", teamId)
                    .build())
            .retrieve()
            .onStatus(HttpStatusCode::isError, (request, response) -> {
                throw new ErroreApiEsterna("L'API esterna ha risposto con errore HTTP " + response.getStatusCode());
            })
            .body(JsonNode.class);
}

// 2. Statistiche singoli calciatori in una stagione
@Cacheable(value = "statisticheCalciatori", key = "{#leagueId, #seasonId, #teamId, #page}")
public JsonNode getStatisticheCalciatore(int leagueId, int seasonId, int teamId, int page) {
    return restClient.get()
            .uri(uriBuilder -> uriBuilder
                    .path("/players")
                    .queryParam("league", leagueId)
                    .queryParam("season", seasonId)
                    .queryParam("team", teamId)
                    .queryParam("page", page)
                    .build())
            .retrieve()
            .onStatus(HttpStatusCode::isError, (request, response) -> {
                throw new ErroreApiEsterna("L'API esterna ha risposto con errore HTTP " + response.getStatusCode());
            })
            .body(JsonNode.class);
}

// 3. Classifiche storiche (2022-2024 su piano free)
@Cacheable(value = "classificheStorico", key = "{#leagueId, #seasonId}")
public JsonNode getClassificheStorico(int leagueId, int seasonId) {
    return restClient.get()
            .uri(uriBuilder -> uriBuilder
                    .path("/standings")
                    .queryParam("league", leagueId)
                    .queryParam("season", seasonId)
                    .build())
            .retrieve()
            .onStatus(HttpStatusCode::isError, (request, response) -> {
                throw new ErroreApiEsterna("L'API esterna ha risposto con errore HTTP " + response.getStatusCode());
            })
            .body(JsonNode.class);
}

// 4. Scontri diretti storici (path corretto: /fixtures/headtohead)
@Cacheable(value = "scontriDirettiStorico", key = "{#teamUno, #teamDue}")
public JsonNode getScontriDirettiStorico(int teamUno, int teamDue) {
    return restClient.get()
            .uri(uriBuilder -> uriBuilder
                    .path("/fixtures/headtohead")
                    .queryParam("h2h", teamUno + "-" + teamDue)
                    .build())
            .retrieve()
            .onStatus(HttpStatusCode::isError, (request, response) -> {
                throw new ErroreApiEsterna("L'API esterna ha risposto con errore HTTP " + response.getStatusCode());
            })
            .body(JsonNode.class);
}

// 5. Previsioni algoritmiche (richiede fixtureId, non teamId)
@Cacheable(value = "previsioniAlgoritmo", key = "#fixtureId")
public JsonNode getPrevisioneAlgoritmo(int fixtureId) {
    return restClient.get()
            .uri(uriBuilder -> uriBuilder
                    .path("/predictions")
                    .queryParam("fixture", fixtureId)
                    .build())
            .retrieve()
            .onStatus(HttpStatusCode::isError, (request, response) -> {
                throw new ErroreApiEsterna("L'API esterna ha risposto con errore HTTP " + response.getStatusCode());
            })
            .body(JsonNode.class);
}


}