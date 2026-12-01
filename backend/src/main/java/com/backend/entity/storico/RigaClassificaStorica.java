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
    name = "riga_classifica_storica",
    uniqueConstraints = @UniqueConstraint(columnNames = {"league_id", "season", "squadra_id"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RigaClassificaStorica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "league_id", nullable = false)
    private Integer leagueId;

    @Column(nullable = false)
    private Integer season;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "squadra_id", nullable = false)
    private SquadraStorica squadra;

    private Integer posizione;
    private Integer punti;
    private Integer differenzaGol;
    private String forma;

    private Integer giocate;
    private Integer vittorie;
    private Integer pareggi;
    private Integer sconfitte;
    private Integer golFatti;
    private Integer golSubiti;
}