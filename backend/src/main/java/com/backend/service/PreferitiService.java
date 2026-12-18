package com.backend.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.backend.entity.CompetizionePreferita;
import com.backend.entity.SquadraPreferita;
import com.backend.entity.Utente;
import com.backend.entity.dto.CompetizionePreferitaDto;
import com.backend.entity.dto.PreferitiUtenteDto;
import com.backend.entity.dto.SquadraPreferitaDto;
import com.backend.repository.CompetizionePreferitaRepository;
import com.backend.repository.SquadraPreferitaRepository;
import com.backend.repository.UtenteRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PreferitiService {

    private final UtenteRepository utenteRepository;
    private final SquadraPreferitaRepository squadraPreferitaRepository;
    private final CompetizionePreferitaRepository competizionePreferitaRepository;

    @Transactional(readOnly = true)
    public PreferitiUtenteDto getPreferitiUtente(Long utenteId) {
        verificaUtente(utenteId);
        return new PreferitiUtenteDto(getSquadre(utenteId), getCompetizioni(utenteId));
    }

    @Transactional(readOnly = true)
    public List<SquadraPreferitaDto> getSquadrePreferite(Long utenteId) {
        verificaUtente(utenteId);
        return getSquadre(utenteId);
    }

    @Transactional
    public SquadraPreferitaDto aggiungiSquadraPreferita(Long utenteId, SquadraPreferitaDto dto) {
        if (dto == null || dto.footballDataTeamId() == null || dto.nome() == null || dto.nome().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ID squadra e nome sono obbligatori");
        }

        Utente utente = trovaUtente(utenteId);
        return squadraPreferitaRepository
                .findByUtente_IdAndFootballDataTeamId(utenteId, dto.footballDataTeamId())
                .map(this::toDto)
                .orElseGet(() -> {
                    SquadraPreferita squadra = new SquadraPreferita(
                            null,
                            utente,
                            dto.footballDataTeamId(),
                            dto.nome(),
                            dto.stemma(),
                            dto.competitionCode()
                    );
                    return toDto(squadraPreferitaRepository.save(squadra));
                });
    }

    @Transactional
    public void rimuoviSquadraPreferita(Long utenteId, Integer footballDataTeamId) {
        squadraPreferitaRepository.deleteByUtente_IdAndFootballDataTeamId(utenteId, footballDataTeamId);
    }

    @Transactional(readOnly = true)
    public List<CompetizionePreferitaDto> getCompetizioniPreferite(Long utenteId) {
        verificaUtente(utenteId);
        return getCompetizioni(utenteId);
    }

    @Transactional
    public CompetizionePreferitaDto aggiungiCompetizionePreferita(Long utenteId, CompetizionePreferitaDto dto) {
        if (dto == null || dto.competitionId() == null || dto.name() == null || dto.name().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ID competizione e nome sono obbligatori");
        }

        Utente utente = trovaUtente(utenteId);
        return competizionePreferitaRepository
                .findByUtente_IdAndCompetitionId(utenteId, dto.competitionId())
                .map(this::toDto)
                .orElseGet(() -> {
                    CompetizionePreferita competizione = new CompetizionePreferita(
                            null,
                            utente,
                            dto.competitionId(),
                            dto.code(),
                            dto.name(),
                            dto.emblem()
                    );
                    return toDto(competizionePreferitaRepository.save(competizione));
                });
    }

    @Transactional
    public void rimuoviCompetizionePreferita(Long utenteId, Integer competitionId) {
        competizionePreferitaRepository.deleteByUtente_IdAndCompetitionId(utenteId, competitionId);
    }

    private List<SquadraPreferitaDto> getSquadre(Long utenteId) {
        return squadraPreferitaRepository.findByUtente_IdOrderByNomeAsc(utenteId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    private List<CompetizionePreferitaDto> getCompetizioni(Long utenteId) {
        return competizionePreferitaRepository.findByUtente_IdOrderByNameAsc(utenteId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    private void verificaUtente(Long utenteId) {
        trovaUtente(utenteId);
    }

    private Utente trovaUtente(Long utenteId) {
        return utenteRepository.findById(utenteId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utente non trovato"));
    }

    private SquadraPreferitaDto toDto(SquadraPreferita squadra) {
        return new SquadraPreferitaDto(
                squadra.getFootballDataTeamId(),
                squadra.getNome(),
                squadra.getStemma(),
                squadra.getCompetitionCode()
        );
    }

    private CompetizionePreferitaDto toDto(CompetizionePreferita competizione) {
        return new CompetizionePreferitaDto(
                competizione.getCompetitionId(),
                competizione.getCode(),
                competizione.getName(),
                competizione.getEmblem()
        );
    }
}
