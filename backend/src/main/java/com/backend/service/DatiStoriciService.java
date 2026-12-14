package com.backend.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.backend.entity.dto.RigaClassificaDto;
import com.backend.entity.storico.RigaClassificaStorica;
import com.backend.entity.storico.SquadraStorica;
import com.backend.repository.storico.RigaClassificaStoricaRepository;
import com.backend.repository.storico.SquadraStoricaRepository;

import jakarta.transaction.Transactional;
import tools.jackson.databind.JsonNode;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DatiStoriciService {

    public final RigaClassificaStoricaRepository rigaClassificaStoricaRepository;
    public final SquadraStoricaRepository squadraStoricaRepository;
    public final ApiFootballService apiFootballService;

    @Transactional
    public List<RigaClassificaDto> getClassificaStorica(int leagueId, int season) {
        // 1. Controllo preventivo su MySQL
        List<RigaClassificaStorica> classificaDb = rigaClassificaStoricaRepository
                .findByLeagueIdAndSeasonOrderByPosizioneAsc(leagueId, season);

        if (!classificaDb.isEmpty()) {
            System.out.println("classifica gia presente nel db");
            return classificaDb.stream()
                    .map(this::toDto)
                    .toList();
        }

        // 2. Recupero dall'API esterna (navigazione sicura con .path)
        JsonNode root = apiFootballService.getClassificheStorico(leagueId, season);
        JsonNode arrayClassifica = root.path("response")
                .path(0)
                .path("league")
                .path("standings")
                .path(0);

        if (!arrayClassifica.isArray() || arrayClassifica.isEmpty()) {
            return List.of();
        }

        // 3. Parsing e costruzione delle entità
        List<RigaClassificaStorica> nuoveRighe = new ArrayList<>();
        for (JsonNode nodo : arrayClassifica) {
            SquadraStorica squadra = risolviSquadra(nodo.path("team"));
            nuoveRighe.add(creaRigaClassifica(nodo, squadra, leagueId, season));
        }

        // 4. Salvataggio su MySQL e conversione in DTO
        System.out.println("classifica recuperata e ora la salbo pure sul dio bono");
        return rigaClassificaStoricaRepository.saveAll(nuoveRighe).stream()

                .map(this::toDto)
                .toList();
    }

    private SquadraStorica risolviSquadra(JsonNode teamNode) {
        int teamId = teamNode.path("id").asInt();

        return squadraStoricaRepository.findById(teamId)
                .orElseGet(() -> {
                    SquadraStorica nuova = new SquadraStorica();
                    nuova.setId(teamId);
                    nuova.setNome(teamNode.path("name").asString());
                    nuova.setLogo(teamNode.path("logo").asString());
                    return squadraStoricaRepository.save(nuova);
                });
    }

    private RigaClassificaStorica creaRigaClassifica(
            JsonNode nodo, SquadraStorica squadra, int leagueId, int season) {

        JsonNode all = nodo.path("all");
        JsonNode goals = all.path("goals");
        JsonNode formNode = nodo.path("form");

        RigaClassificaStorica riga = new RigaClassificaStorica();
        riga.setLeagueId(leagueId);
        riga.setSeason(season);
        riga.setSquadra(squadra);
        riga.setPosizione(nodo.path("rank").asInt());
        riga.setPunti(nodo.path("points").asInt());
        riga.setDifferenzaGol(nodo.path("goalsDiff").asInt());
        riga.setForma(formNode.isNull() || formNode.isMissingNode() ? null : formNode.asString());

        riga.setGiocate(all.path("played").asInt());
        riga.setVittorie(all.path("win").asInt());
        riga.setPareggi(all.path("draw").asInt());
        riga.setSconfitte(all.path("lose").asInt());
        riga.setGolFatti(goals.path("for").asInt());
        riga.setGolSubiti(goals.path("against").asInt());

        return riga;
    }

    private RigaClassificaDto toDto(RigaClassificaStorica entity) {
        SquadraStorica squadra = entity.getSquadra();
        return new RigaClassificaDto(
                entity.getPosizione(),
                squadra.getId(),
                squadra.getNome(),
                squadra.getLogo(),
                entity.getGiocate(),
                entity.getVittorie(),
                entity.getPareggi(),
                entity.getSconfitte(),
                entity.getGolFatti(),
                entity.getGolSubiti(),
                entity.getDifferenzaGol(),
                entity.getPunti(),
                entity.getForma());
    }

}
