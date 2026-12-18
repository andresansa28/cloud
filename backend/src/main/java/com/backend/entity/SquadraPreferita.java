package com.backend.entity;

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
        name = "squadra_preferita",
        uniqueConstraints = @UniqueConstraint(columnNames = {"utente_id", "football_data_team_id"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SquadraPreferita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "utente_id", nullable = false)
    private Utente utente;

    @Column(name = "football_data_team_id", nullable = false)
    private Integer footballDataTeamId;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = true)
    private String stemma;

    @Column(nullable = true)
    private String competitionCode;
}
