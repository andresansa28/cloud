package com.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "squadra_football_data")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SquadraFootballData {

    @Id
    private Integer id;

    @Column(nullable = false)
    private String name;

    private String shortName;

    private String tla;

    private String competitionCode;

    private String alias;

    private Boolean daCampionato = false;
}
