package com.backend.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.backend.entity.Area;
import com.backend.entity.Competizione;
import com.backend.entity.dto.AreaDto;
import com.backend.entity.dto.CompetizioneDto;
import com.backend.entity.dto.ModuloSquadraDto;
import com.backend.entity.dto.PrestazioneCalciatoreDto;
import com.backend.entity.dto.RigaClassificaDto;
import com.backend.entity.dto.StatisticaSquadraDto;
import com.backend.entity.storico.CalciatoreStorico;
import com.backend.entity.storico.ModuloSquadraStorica;
import com.backend.entity.storico.PrestazioneCalciatoreStorica;
import com.backend.entity.storico.RigaClassificaStorica;
import com.backend.entity.storico.SquadraStorica;
import com.backend.entity.storico.StatisticaSquadraStorica;
import com.backend.repository.AreaRepository;
import com.backend.repository.CompetizioneRepository;
import com.backend.repository.storico.CalciatoreStoricoRepository;
import com.backend.repository.storico.PrestazioneCalciatoreStoricaRepository;
import com.backend.repository.storico.RigaClassificaStoricaRepository;
import com.backend.repository.storico.SquadraStoricaRepository;
import com.backend.repository.storico.StatisticaSquadraStoricaRepository;

import lombok.RequiredArgsConstructor;
import tools.jackson.databind.JsonNode;

@Service
@RequiredArgsConstructor
public class DatiStoriciService {

    private final RigaClassificaStoricaRepository rigaClassificaStoricaRepository;
    private final StatisticaSquadraStoricaRepository statisticaSquadraStoricaRepository;
    private final PrestazioneCalciatoreStoricaRepository prestazioneCalciatoreStoricaRepository;
    private final SquadraStoricaRepository squadraStoricaRepository;
    private final CalciatoreStoricoRepository calciatoreStoricoRepository;
    private final ApiFootballService apiFootballService;
    private final FootballOrgService footballOrgService;
    private final CompetizioneRepository competizioneRepository;
    private final AreaRepository areaRepository;


    @Transactional
    public List<RigaClassificaDto> getClassificaStorica(int leagueId, int season) {
        List<RigaClassificaStorica> classificaDb =
                rigaClassificaStoricaRepository.findByLeagueIdAndSeasonOrderByPosizioneAsc(leagueId, season);
        if (!classificaDb.isEmpty()) {
            return classificaDb.stream().map(this::toDto).toList();
        }

        JsonNode arrayClassifica = apiFootballService.getClassificheStorico(leagueId, season)
                .path("response").path(0).path("league").path("standings").path(0);
        if (!arrayClassifica.isArray() || arrayClassifica.isEmpty()) {
            return List.of();
        }

        List<RigaClassificaStorica> nuoveRighe = new ArrayList<>();
        for (JsonNode nodo : arrayClassifica) {
            SquadraStorica squadra = risolviSquadra(nodo.path("team"));
            nuoveRighe.add(creaRigaClassifica(nodo, squadra, leagueId, season));
        }

        return rigaClassificaStoricaRepository.saveAll(nuoveRighe).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public StatisticaSquadraDto getStatisticheSquadraStorica(int leagueId, int season, int teamId) {
        return statisticaSquadraStoricaRepository
                .findByLeagueIdAndSeasonAndSquadraId(leagueId, season, teamId)
                .map(this::toDto)
                .orElseGet(() -> scaricaESalvaStatisticaSquadra(leagueId, season, teamId));
    }

    private StatisticaSquadraDto scaricaESalvaStatisticaSquadra(int leagueId, int season, int teamId) {
        JsonNode response = apiFootballService.getStatisticheSquadra(leagueId, season, teamId).path("response");
        if (!response.isObject() || response.isEmpty()) {
            return null;
        }

        SquadraStorica squadra = risolviSquadra(response.path("team"), teamId);
        StatisticaSquadraStorica salvata = statisticaSquadraStoricaRepository.save(
                creaStatisticaSquadra(response, squadra, leagueId, season));

        return toDto(salvata);
    }

    @Transactional
    public List<PrestazioneCalciatoreDto> getPrestazioniCalciatoriStoriche(int leagueId, int season, int teamId) {
        List<PrestazioneCalciatoreStorica> prestazioniDb =
                prestazioneCalciatoreStoricaRepository.findByLeagueIdAndSeasonAndSquadraId(leagueId, season, teamId);
        if (!prestazioniDb.isEmpty()) {
            return prestazioniDb.stream().map(this::toDto).toList();
        }

        JsonNode primaPagina = apiFootballService.getStatisticheCalciatore(leagueId, season, teamId, 1);
        int pagineTotali = Math.max(1, primaPagina.path("paging").path("total").asInt(1));

        Map<Integer, JsonNode> calciatoriUnici = new LinkedHashMap<>();
        raccogliCalciatoriDaPagina(primaPagina, calciatoriUnici);
        for (int page = 2; page <= pagineTotali; page++) {
            raccogliCalciatoriDaPagina(
                    apiFootballService.getStatisticheCalciatore(leagueId, season, teamId, page),
                    calciatoriUnici);
        }

        List<PrestazioneCalciatoreStorica> nuovePrestazioni = new ArrayList<>();
        SquadraStorica squadra = null;

        for (JsonNode elemento : calciatoriUnici.values()) {
            JsonNode statNode = selezionaStatistica(elemento.path("statistics"), leagueId, teamId);
            if (!statNode.isObject()) {
                continue;
            }
            if (squadra == null) {
                squadra = risolviSquadra(statNode.path("team"), teamId);
            }
            CalciatoreStorico calciatore = risolviCalciatore(elemento.path("player"));
            nuovePrestazioni.add(creaPrestazioneCalciatore(statNode, calciatore, squadra, leagueId, season));
        }

        if (nuovePrestazioni.isEmpty()) {
            return List.of();
        }

        return prestazioneCalciatoreStoricaRepository.saveAll(nuovePrestazioni).stream()
                .map(this::toDto)
                .toList();
    }

    private SquadraStorica risolviSquadra(JsonNode teamNode) {
        return risolviSquadra(teamNode, 0);
    }

    private SquadraStorica risolviSquadra(JsonNode teamNode, int teamIdFallback) {
        int idNodo = teamNode.path("id").asInt(0);
        int teamId = idNodo > 0 ? idNodo : teamIdFallback;

        return squadraStoricaRepository.findById(teamId).orElseGet(() -> {
            SquadraStorica nuova = new SquadraStorica();
            nuova.setId(teamId);
            String nome = testoONull1(teamNode.path("name"));
            nuova.setNome(nome != null ? nome : "Squadra " + teamId);
            nuova.setLogo(testoONull1(teamNode.path("logo")));
            return squadraStoricaRepository.save(nuova);
        });
    }

    private CalciatoreStorico risolviCalciatore(JsonNode playerNode) {
        int calciatoreId = playerNode.path("id").asInt();

        return calciatoreStoricoRepository.findById(calciatoreId).orElseGet(() -> {
            CalciatoreStorico nuovo = new CalciatoreStorico();
            nuovo.setId(calciatoreId);
            nuovo.setNome(testoONull1(playerNode.path("name")));
            nuovo.setEta(interoONull(playerNode.path("age")));
            nuovo.setNazionalita(testoONull1(playerNode.path("nationality")));
            nuovo.setPhoto(testoONull1(playerNode.path("photo")));
            return calciatoreStoricoRepository.save(nuovo);
        });
    }

    private RigaClassificaStorica creaRigaClassifica(
            JsonNode nodo, SquadraStorica squadra, int leagueId, int season) {
        JsonNode all = nodo.path("all");
        JsonNode goals = all.path("goals");

        RigaClassificaStorica riga = new RigaClassificaStorica();
        riga.setLeagueId(leagueId);
        riga.setSeason(season);
        riga.setSquadra(squadra);
        riga.setPosizione(nodo.path("rank").asInt(0));
        riga.setPunti(nodo.path("points").asInt(0));
        riga.setDifferenzaGol(nodo.path("goalsDiff").asInt(0));
        riga.setForma(testoONull1(nodo.path("form")));
        riga.setGiocate(all.path("played").asInt(0));
        riga.setVittorie(all.path("win").asInt(0));
        riga.setPareggi(all.path("draw").asInt(0));
        riga.setSconfitte(all.path("lose").asInt(0));
        riga.setGolFatti(goals.path("for").asInt(0));
        riga.setGolSubiti(goals.path("against").asInt(0));
        return riga;
    }

    private StatisticaSquadraStorica creaStatisticaSquadra(
            JsonNode response, SquadraStorica squadra, int leagueId, int season) {
        JsonNode fixtures = response.path("fixtures");
        JsonNode played = fixtures.path("played");
        JsonNode wins = fixtures.path("wins");
        JsonNode draws = fixtures.path("draws");
        JsonNode loses = fixtures.path("loses");

        JsonNode goalsFor = response.path("goals").path("for");
        JsonNode goalsAgainst = response.path("goals").path("against");
        JsonNode minFor = goalsFor.path("minute");
        JsonNode minAgainst = goalsAgainst.path("minute");

        StatisticaSquadraStorica stat = new StatisticaSquadraStorica();
        stat.setLeagueId(leagueId);
        stat.setSeason(season);
        stat.setSquadra(squadra);
        stat.setForma(testoONull1(response.path("form")));

        stat.setGiocateCasa(played.path("home").asInt(0));
        stat.setGiocateTrasferta(played.path("away").asInt(0));
        stat.setGiocateTotali(played.path("total").asInt(0));

        stat.setVittorieCasa(wins.path("home").asInt(0));
        stat.setVittorieTrasferta(wins.path("away").asInt(0));
        stat.setVittorieTotali(wins.path("total").asInt(0));

        stat.setPareggiCasa(draws.path("home").asInt(0));
        stat.setPareggiTrasferta(draws.path("away").asInt(0));
        stat.setPareggiTotali(draws.path("total").asInt(0));

        stat.setSconfitteCasa(loses.path("home").asInt(0));
        stat.setSconfitteTrasferta(loses.path("away").asInt(0));
        stat.setSconfitteTotali(loses.path("total").asInt(0));

        stat.setGolFattiCasa(goalsFor.path("total").path("home").asInt(0));
        stat.setGolFattiTrasferta(goalsFor.path("total").path("away").asInt(0));
        stat.setGolFattiTotali(goalsFor.path("total").path("total").asInt(0));

        stat.setGolSubitiCasa(goalsAgainst.path("total").path("home").asInt(0));
        stat.setGolSubitiTrasferta(goalsAgainst.path("total").path("away").asInt(0));
        stat.setGolSubitiTotali(goalsAgainst.path("total").path("total").asInt(0));

        stat.setCleanSheetTotali(response.path("clean_sheet").path("total").asInt(0));
        stat.setSenzaSegnareTotali(response.path("failed_to_score").path("total").asInt(0));

        stat.setGolFatti0_15(minFor.path("0-15").path("total").asInt(0));
        stat.setGolFatti16_30(minFor.path("16-30").path("total").asInt(0));
        stat.setGolFatti31_45(minFor.path("31-45").path("total").asInt(0));
        stat.setGolFatti46_60(minFor.path("46-60").path("total").asInt(0));
        stat.setGolFatti61_75(minFor.path("61-75").path("total").asInt(0));
        stat.setGolFatti76_90(minFor.path("76-90").path("total").asInt(0));

        stat.setGolSubiti0_15(minAgainst.path("0-15").path("total").asInt(0));
        stat.setGolSubiti16_30(minAgainst.path("16-30").path("total").asInt(0));
        stat.setGolSubiti31_45(minAgainst.path("31-45").path("total").asInt(0));
        stat.setGolSubiti46_60(minAgainst.path("46-60").path("total").asInt(0));
        stat.setGolSubiti61_75(minAgainst.path("61-75").path("total").asInt(0));
        stat.setGolSubiti76_90(minAgainst.path("76-90").path("total").asInt(0));

        JsonNode lineups = response.path("lineups");
        if (lineups.isArray()) {
            for (JsonNode nodoModulo : lineups) {
                ModuloSquadraStorica modulo = new ModuloSquadraStorica();
                modulo.setModulo(testoONull1(nodoModulo.path("formation")));
                modulo.setPartiteGiocate(nodoModulo.path("played").asInt(0));
                stat.addModulo(modulo);
            }
        }
        return stat;
    }

    private PrestazioneCalciatoreStorica creaPrestazioneCalciatore(
            JsonNode statNode, CalciatoreStorico calciatore, SquadraStorica squadra, int leagueId, int season) {
        JsonNode games = statNode.path("games");
        JsonNode shots = statNode.path("shots");
        JsonNode goals = statNode.path("goals");
        JsonNode passes = statNode.path("passes");
        JsonNode tackles = statNode.path("tackles");
        JsonNode cards = statNode.path("cards");

        PrestazioneCalciatoreStorica p = new PrestazioneCalciatoreStorica();
        p.setLeagueId(leagueId);
        p.setSeason(season);
        p.setCalciatore(calciatore);
        p.setSquadra(squadra);
        p.setPosizione(testoONull1(games.path("position")));
        p.setPresenze(games.path("appearences").asInt(0));
        p.setMinuti(games.path("minutes").asInt(0));
        p.setVoto(parseVoto(games.path("rating")));
        p.setTiriTotali(shots.path("total").asInt(0));
        p.setTiriInPorta(shots.path("on").asInt(0));
        p.setGol(goals.path("total").asInt(0));
        p.setAssist(goals.path("assists").asInt(0));
        p.setPassaggiChiave(passes.path("key").asInt(0));
        p.setContrasti(tackles.path("total").asInt(0));
        p.setGialli(cards.path("yellow").asInt(0));
        p.setRossi(cards.path("red").asInt(0));
        return p;
    }

    private void raccogliCalciatoriDaPagina(JsonNode pagina, Map<Integer, JsonNode> target) {
        JsonNode response = pagina.path("response");
        if (!response.isArray()) {
            return;
        }
        for (JsonNode elemento : response) {
            int playerId = elemento.path("player").path("id").asInt(0);
            if (playerId > 0) {
                target.putIfAbsent(playerId, elemento);
            }
        }
    }

    private JsonNode selezionaStatistica(JsonNode statisticsArray, int leagueId, int teamId) {
        if (!statisticsArray.isArray() || statisticsArray.isEmpty()) {
            return statisticsArray.path(0); // restituisce MissingNode se vuoto
        }
        for (JsonNode stat : statisticsArray) {
            if (stat.path("league").path("id").asInt(-1) == leagueId
                    && stat.path("team").path("id").asInt(-1) == teamId) {
                return stat;
            }
        }
        return statisticsArray.path(0);
    }


    private RigaClassificaDto toDto(RigaClassificaStorica e) {
        SquadraStorica s = e.getSquadra();
        return new RigaClassificaDto(
                e.getPosizione(), s.getId(), s.getNome(), s.getLogo(),
                e.getGiocate(), e.getVittorie(), e.getPareggi(), e.getSconfitte(),
                e.getGolFatti(), e.getGolSubiti(), e.getDifferenzaGol(), e.getPunti(), e.getForma());
    }

    private StatisticaSquadraDto toDto(StatisticaSquadraStorica e) {
        List<Integer> golFattiFasce = List.of(
                e.getGolFatti0_15(), e.getGolFatti16_30(), e.getGolFatti31_45(),
                e.getGolFatti46_60(), e.getGolFatti61_75(), e.getGolFatti76_90());

        List<Integer> golSubitiFasce = List.of(
                e.getGolSubiti0_15(), e.getGolSubiti16_30(), e.getGolSubiti31_45(),
                e.getGolSubiti46_60(), e.getGolSubiti61_75(), e.getGolSubiti76_90());

        List<ModuloSquadraDto> moduli = e.getModuli().stream()
                .map(m -> new ModuloSquadraDto(m.getModulo(), m.getPartiteGiocate()))
                .toList();

        return new StatisticaSquadraDto(
                e.getForma(),
                e.getGiocateCasa(), e.getGiocateTrasferta(), e.getGiocateTotali(),
                e.getVittorieCasa(), e.getVittorieTrasferta(), e.getVittorieTotali(),
                e.getPareggiCasa(), e.getPareggiTrasferta(), e.getPareggiTotali(),
                e.getSconfitteCasa(), e.getSconfitteTrasferta(), e.getSconfitteTotali(),
                e.getCleanSheetTotali(), e.getSenzaSegnareTotali(),
                e.getGolFattiCasa(), e.getGolFattiTrasferta(), e.getGolFattiTotali(),
                e.getGolSubitiCasa(), e.getGolSubitiTrasferta(), e.getGolSubitiTotali(),
                golFattiFasce, golSubitiFasce, moduli);
    }

    private PrestazioneCalciatoreDto toDto(PrestazioneCalciatoreStorica e) {
        CalciatoreStorico c = e.getCalciatore();
        return new PrestazioneCalciatoreDto(
                c.getId(), c.getNome(), c.getEta(), c.getNazionalita(), c.getPhoto(),
                e.getPosizione(), e.getPresenze(), e.getMinuti(), e.getVoto(),
                e.getTiriTotali(), e.getTiriInPorta(), e.getGol(), e.getAssist(),
                e.getPassaggiChiave(), e.getContrasti(), e.getGialli(), e.getRossi());
    }

    private String testoONull1(JsonNode nodo) {
        if (nodo.isNull() || nodo.isMissingNode()) {
            return null;
        }
        String testo = nodo.asString();
        return testo.isBlank() ? null : testo;
    }

    private Integer interoONull(JsonNode nodo) {
        return nodo.isNumber() ? nodo.asInt() : null;
    }

    private Double parseVoto(JsonNode nodo) {
        if (nodo.isNumber()) {
            return nodo.asDouble();
        }
        String valore = testoONull1(nodo);
        if (valore == null) {
            return null;
        }
        try {
            return Double.parseDouble(valore);
        } catch (NumberFormatException e) {
            return null;
        }
    }


    private static final Map<Integer, Integer> MAPPA_API_FOOTBALL_ID = Map.ofEntries(
        Map.entry(2019, 135), // Serie A 
        Map.entry(2021, 39),  // Premier League 
        Map.entry(2001, 2),   // Champions league
        Map.entry(2014, 140), // liga spagnola
        Map.entry(2002, 78),  // Bundesliga 
        Map.entry(2015, 61),  // Ligue 1
        Map.entry(2003, 88),  // Eredivisie
        Map.entry(2017, 94),  // Primeira Liga
        Map.entry(2016, 40),  // Championship 
        Map.entry(2013, 71),  // Campionato brasile
        Map.entry(2000, 1),   // mondiali
        Map.entry(2018, 4),   // europei
        Map.entry(2152, 13)   // coppa libertadores
);

    @Transactional
    public List<CompetizioneDto> getCampionatiPredefiniti() {
       
        List<Competizione> campionatiDb = competizioneRepository.findAll();
        if (!campionatiDb.isEmpty()) {
            return campionatiDb.stream().map(this::toDto).toList();
        }

        JsonNode competizioniJson = footballOrgService.getAllCompetizioni().path("competitions");
        if (!competizioniJson.isArray() || competizioniJson.isEmpty()) {
            return List.of();
        }

        // 3. Parsing, risoluzione aree senza duplicati e mapping apiFootballId
        Map<Integer, Area> areeGestite = new HashMap<>();
        List<Competizione> nuoveCompetizioni = new ArrayList<>();

        for (JsonNode comp : competizioniJson) {
            int footballDataId = comp.path("id").asInt();
            Area area = risolviArea(comp.path("area"), areeGestite);

            Competizione c = new Competizione();
            c.setId(footballDataId);
            c.setApiFootballId(MAPPA_API_FOOTBALL_ID.getOrDefault(footballDataId, 0));
            c.setName(testoONull(comp.path("name")));
            c.setCode(testoONull(comp.path("code")));
            c.setType(testoONull(comp.path("type")));
            c.setEmblem(testoONull(comp.path("emblem")));
            c.setArea(area);

            nuoveCompetizioni.add(c);
        }

    return competizioneRepository.saveAll(nuoveCompetizioni).stream()
            .map(this::toDto)
            .toList();
}

    private Area risolviArea(JsonNode areaNode, Map<Integer, Area> areeGestite) {
        int areaId = areaNode.path("id").asInt(0);
        if (areaId <= 0) {
            return null;
        }
        if (areeGestite.containsKey(areaId)) {
            return areeGestite.get(areaId);
        }

        Area area = areaRepository.findById(areaId).orElseGet(() -> {
            Area nuova = new Area();
            nuova.setId(areaId);
            nuova.setName(testoONull(areaNode.path("name")));
            nuova.setCode(testoONull(areaNode.path("code")));
            nuova.setFlag(testoONull(areaNode.path("flag")));
            return areaRepository.save(nuova);
        });

        areeGestite.put(areaId, area);
        return area;
    }

    private CompetizioneDto toDto(Competizione c) {
        Area a = c.getArea();
        AreaDto areaDto = (a != null)
                ? new AreaDto(a.getId(), a.getName(), a.getCode(), a.getFlag())
                : null;

        return new CompetizioneDto(
                c.getId(),
                c.getName(),
                c.getCode(),
                c.getType(),
                c.getEmblem(),
                areaDto
        );
    }

    private String testoONull(JsonNode nodo) {
        if (nodo.isNull() || nodo.isMissingNode()) {
            return null;
        }
        String testo = nodo.asString();
        return testo.isBlank() ? null : testo;
    }
}