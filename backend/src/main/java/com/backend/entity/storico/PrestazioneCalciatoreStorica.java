package com.backend.entity.storico;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
    name = "prestazione_calciatore_storica",
    uniqueConstraints = @UniqueConstraint(columnNames = {"league_id", "season", "squadra_id", "calciatore_id"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PrestazioneCalciatoreStorica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "league_id", nullable = false)
    private Integer leagueId;

    @Column(nullable = false)
    private Integer season;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "calciatore_id", nullable = false)
    private CalciatoreStorico calciatore;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "squadra_id", nullable = false)
    private SquadraStorica squadra;

    private String posizione;
    private Integer presenze;
    private Integer minuti;
    private Double voto;

    private Integer tiriTotali;
    private Integer tiriInPorta;
    private Integer gol;
    private Integer assist;
    private Integer passaggiChiave;
    private Integer contrasti;
    private Integer gialli;
    private Integer rossi;
}