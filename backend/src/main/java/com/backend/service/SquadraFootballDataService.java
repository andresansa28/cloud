package com.backend.service;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.backend.entity.Competizione;
import com.backend.entity.SquadraFootballData;
import com.backend.repository.CompetizioneRepository;
import com.backend.repository.SquadraFootballDataRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.JsonNode;

@Service
@RequiredArgsConstructor
@Slf4j
public class SquadraFootballDataService {

    private static final Set<String> TOKEN_GENERICI = Set.of(
            "fc", "cf", "ac", "as", "ss", "ssc", "us", "uc", "sc", "afc", "bfc", "cfc", "fk",
            "sk", "sv", "tsg", "vfb", "vfl", "rc", "rcd", "cd", "ud", "sd", "ca", "se", "ec",
            "cr", "bsc", "bv", "fsv", "rb", "calcio", "club", "sport", "de", "la", "el", "the",
            "del", "di", "da", "dos", "das", "van", "der", "and");
    private static final Map<String, String> ALIAS_BASE = Map.of(
            "inter", "internazionale milano",
            "psg", "paris saint germain",
            "bayern munich", "bayern munchen",
            "man city", "manchester city",
            "man united", "manchester united",
            "wolves", "wolverhampton wanderers");

    private final SquadraFootballDataRepository squadraFootballDataRepository;
    private final CompetizioneRepository competizioneRepository;
    private final DatiStoriciService datiStoriciService;
    private final FootballOrgService footballOrgService;

    public Map<String, Object> importaTutteLeSquadre() {
        if (competizioneRepository.count() == 0) {
            datiStoriciService.getCampionatiPredefiniti();
        }

        List<Competizione> competizioni = competizioneRepository.findAll().stream()
                .filter(competizione -> competizione.getCode() != null
                        && !competizione.getCode().isBlank())
                .sorted(Comparator.comparing((Competizione competizione) -> !isLeague(competizione)))
                .toList();
        List<String> errori = new ArrayList<>();
        int competizioniImportate = 0;
        int competizioniFallite = 0;
        int squadreInserite = 0;
        int squadreAggiornate = 0;

        for (int i = 0; i < competizioni.size(); i++) {
            Competizione competizione = competizioni.get(i);
            boolean isLeague = isLeague(competizione);
            log.info("[{}/{}] Importazione squadre da {} ({}, type={})",
                    i + 1, competizioni.size(), competizione.getCode(),
                    competizione.getName(), competizione.getType());

            try {
                JsonNode root = footballOrgService.getSquadreCompetizione(competizione.getCode());
                JsonNode teams = root == null ? null : root.path("teams");
                if (teams == null || !teams.isArray()) {
                    throw new IllegalStateException("Risposta senza una lista teams valida");
                }

                Map<Integer, SquadraFootballData> batch = new LinkedHashMap<>();
                Set<Integer> nuoveIds = new HashSet<>();
                Set<Integer> aggiornateIds = new HashSet<>();

                for (JsonNode team : teams) {
                    int id = team.path("id").asInt();
                    String name = team.path("name").asString();
                    if (id <= 0 || name == null || name.isBlank()) {
                        continue;
                    }

                    SquadraFootballData squadra = batch.get(id);
                    if (squadra == null) {
                        Optional<SquadraFootballData> esistente = squadraFootballDataRepository.findById(id);
                        if (esistente.isPresent()) {
                            squadra = esistente.get();
                            aggiornateIds.add(id);
                        } else {
                            squadra = new SquadraFootballData();
                            squadra.setId(id);
                            squadra.setCompetitionCode(competizione.getCode());
                            squadra.setDaCampionato(isLeague);
                            nuoveIds.add(id);
                        }
                        batch.put(id, squadra);
                    }

                    squadra.setName(name);
                    squadra.setShortName(team.path("shortName").asString());
                    squadra.setTla(team.path("tla").asString());
                    if (!nuoveIds.contains(id) && !Boolean.TRUE.equals(squadra.getDaCampionato())) {
                        squadra.setCompetitionCode(competizione.getCode());
                        squadra.setDaCampionato(isLeague);
                    }
                }

                squadraFootballDataRepository.saveAll(batch.values());
                squadreInserite += nuoveIds.size();
                squadreAggiornate += aggiornateIds.size();
                competizioniImportate++;
            } catch (Exception ex) {
                competizioniFallite++;
                String dettaglio = competizione.getCode() + ": "
                        + (ex.getMessage() == null ? ex.getClass().getSimpleName() : ex.getMessage());
                errori.add(dettaglio);
                log.error("Errore importando la competizione {}: {}",
                        competizione.getCode(), ex.getMessage(), ex);
            }

            if (i < competizioni.size() - 1) {
                try {
                    Thread.sleep(7000);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    log.warn("Importazione squadre interrotta dopo la competizione {}",
                            competizione.getCode());
                    break;
                }
            }
        }

        Map<String, Object> riepilogo = new LinkedHashMap<>();
        riepilogo.put("competizioniTotali", competizioni.size());
        riepilogo.put("competizioniImportate", competizioniImportate);
        riepilogo.put("competizioniFallite", competizioniFallite);
        riepilogo.put("squadreInserite", squadreInserite);
        riepilogo.put("squadreAggiornate", squadreAggiornate);
        riepilogo.put("totaleNelDb", squadraFootballDataRepository.count());
        riepilogo.put("errori", errori);
        return riepilogo;
    }

    public Optional<Map<String, Object>> cercaSquadraPerNome(String teamName, String competitionCode) {
        Optional<SquadraFootballData> trovata = Optional.empty();
        if (teamName != null && !teamName.isBlank()) {
            String queryNorm = normalizzaNome(teamName);
            if (!queryNorm.isEmpty()) {
                List<String> query = new ArrayList<>();
                query.add(queryNorm);
                String alias = ALIAS_BASE.get(queryNorm);
                if (alias != null) {
                    query.add(alias);
                }

                if (competitionCode != null && !competitionCode.isBlank()) {
                    List<SquadraFootballData> candidate =
                            squadraFootballDataRepository.findByCompetitionCodeIgnoreCase(competitionCode.trim());
                    trovata = trovaNellaLista(candidate, query, queryNorm);
                }
                if (trovata.isEmpty()) {
                    trovata = trovaNellaLista(squadraFootballDataRepository.findAll(), query, queryNorm);
                }
            }
        }

        SquadraFootballData squadra = trovata.orElse(null);
        log.info("Lookup squadra '{}' [filtro={}] -> '{}' (id={}, comp={})",
                teamName, competitionCode,
                squadra == null ? null : squadra.getName(),
                squadra == null ? null : squadra.getId(),
                squadra == null ? null : squadra.getCompetitionCode());

        if (squadra == null) {
            return Optional.empty();
        }
        Map<String, Object> risultato = new LinkedHashMap<>();
        risultato.put("id", squadra.getId());
        risultato.put("name", squadra.getName());
        risultato.put("shortName", squadra.getShortName());
        risultato.put("competitionCode", squadra.getCompetitionCode());
        return Optional.of(risultato);
    }

    private Optional<SquadraFootballData> trovaNellaLista(
            List<SquadraFootballData> candidate, List<String> query, String queryNorm) {
        SquadraFootballData miglioreEsatta = null;
        for (SquadraFootballData squadra : candidate) {
            if (matchEsatto(squadra, query, queryNorm)) {
                miglioreEsatta = preferisciCampionato(miglioreEsatta, squadra);
            }
        }
        if (miglioreEsatta != null) {
            return Optional.of(miglioreEsatta);
        }

        SquadraFootballData miglioreContenimento = null;
        double migliorRapporto = 0.0;
        for (SquadraFootballData squadra : candidate) {
            double rapporto = migliorContenimento(squadra, query);
            if (rapporto > migliorRapporto
                    || (rapporto > 0.0 && rapporto == migliorRapporto
                            && isLeague(squadra) && !isLeague(miglioreContenimento))) {
                migliorRapporto = rapporto;
                miglioreContenimento = squadra;
            }
        }
        if (miglioreContenimento != null) {
            return Optional.of(miglioreContenimento);
        }

        SquadraFootballData miglioreSimile = null;
        double migliorPunteggio = 0.0;
        for (SquadraFootballData squadra : candidate) {
            double punteggio = similarita(squadra, query);
            if (punteggio > migliorPunteggio
                    || (punteggio == migliorPunteggio
                            && isLeague(squadra) && !isLeague(miglioreSimile))) {
                migliorPunteggio = punteggio;
                miglioreSimile = squadra;
            }
        }
        return migliorPunteggio >= 0.55 ? Optional.of(miglioreSimile) : Optional.empty();
    }

    private boolean matchEsatto(SquadraFootballData squadra, List<String> query, String queryNorm) {
        List<String> nomi = nomiNormalizzati(squadra);
        for (String variante : query) {
            if (nomi.contains(variante)) {
                return true;
            }
        }
        return queryNorm.equalsIgnoreCase(squadra.getTla());
    }

    private double migliorContenimento(SquadraFootballData squadra, List<String> query) {
        double migliorRapporto = 0.0;
        for (String variante : query) {
            for (String nome : nomiNormalizzati(squadra)) {
                int minLen = Math.min(variante.length(), nome.length());
                int maxLen = Math.max(variante.length(), nome.length());
                if (minLen >= 4
                        && ((" " + variante + " ").contains(" " + nome + " ")
                                || (" " + nome + " ").contains(" " + variante + " "))) {
                    migliorRapporto = Math.max(migliorRapporto, (double) minLen / maxLen);
                }
            }
        }
        return migliorRapporto;
    }

    private double similarita(SquadraFootballData squadra, List<String> query) {
        double migliorPunteggio = 0.0;
        for (String variante : query) {
            for (String nome : nomiNormalizzati(squadra)) {
                migliorPunteggio = Math.max(migliorPunteggio, similaritaTesti(variante, nome));
            }
        }
        return migliorPunteggio;
    }

    private double similaritaTesti(String a, String b) {
        if (a.isEmpty() || b.isEmpty()) {
            return 0.0;
        }
        List<String> tokenA = Arrays.asList(a.split(" "));
        List<String> tokenB = Arrays.asList(b.split(" "));
        Set<String> comuni = new HashSet<>(tokenA);
        comuni.retainAll(new HashSet<>(tokenB));
        double dice = (2.0 * comuni.size()) / (tokenA.size() + tokenB.size());
        int maxLen = Math.max(a.length(), b.length());
        double levenshtein = 1.0 - (double) distanzaLevenshtein(a, b) / maxLen;
        return Math.max(dice, levenshtein);
    }

    private int distanzaLevenshtein(String a, String b) {
        int[] precedente = new int[b.length() + 1];
        for (int j = 0; j <= b.length(); j++) {
            precedente[j] = j;
        }
        for (int i = 1; i <= a.length(); i++) {
            int[] corrente = new int[b.length() + 1];
            corrente[0] = i;
            for (int j = 1; j <= b.length(); j++) {
                int costo = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                corrente[j] = Math.min(
                        Math.min(corrente[j - 1] + 1, precedente[j] + 1),
                        precedente[j - 1] + costo);
            }
            precedente = corrente;
        }
        return precedente[b.length()];
    }

    private List<String> nomiNormalizzati(SquadraFootballData squadra) {
        return List.of(
                normalizzaNome(squadra.getAlias()),
                normalizzaNome(squadra.getShortName()),
                normalizzaNome(squadra.getName()));
    }

    private SquadraFootballData preferisciCampionato(
            SquadraFootballData corrente, SquadraFootballData candidata) {
        if (corrente == null || Boolean.TRUE.equals(candidata.getDaCampionato())
                && !Boolean.TRUE.equals(corrente.getDaCampionato())) {
            return candidata;
        }
        return corrente;
    }

    private boolean isLeague(Competizione competizione) {
        return competizione.getType() != null && "LEAGUE".equalsIgnoreCase(competizione.getType());
    }

    private boolean isLeague(SquadraFootballData squadra) {
        return squadra != null && Boolean.TRUE.equals(squadra.getDaCampionato());
    }

    private String normalizzaNome(String testo) {
        if (testo == null) {
            return "";
        }
        String normalizzato = testo
                .replace("ø", "o").replace("Ø", "o")
                .replace("ß", "ss")
                .replace("ł", "l").replace("Ł", "l")
                .replace("đ", "d").replace("Đ", "d")
                .replace("æ", "ae").replace("Æ", "ae")
                .replace("œ", "oe").replace("Œ", "oe");
        normalizzato = Normalizer.normalize(normalizzato, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", " ")
                .trim();

        if (normalizzato.isEmpty()) {
            return normalizzato;
        }
        String filtrato = Arrays.stream(normalizzato.split("\\s+"))
                .filter(token -> !token.matches("\\d{2,4}"))
                .filter(token -> !TOKEN_GENERICI.contains(token))
                .reduce((primo, successivo) -> primo + " " + successivo)
                .orElse("");
        return filtrato.isEmpty() ? normalizzato : filtrato;
    }
}
